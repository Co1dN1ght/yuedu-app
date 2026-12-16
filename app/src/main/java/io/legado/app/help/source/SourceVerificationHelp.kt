package io.legado.app.help.source

import io.legado.app.R
import io.legado.app.constant.AppLog
import io.legado.app.data.entities.BaseSource
import io.legado.app.domain.gateway.OtherSettingsGateway
import io.legado.app.exception.NoStackTraceException
import io.legado.app.help.CacheManager
import io.legado.app.help.IntentData
import io.legado.app.ui.association.VerificationCodeActivity
import io.legado.app.ui.main.MainActivity
import io.legado.app.utils.isMainThread
import io.legado.app.utils.startActivity
import io.legado.app.utils.toastOnUi
import kotlinx.coroutines.ensureActive
import org.koin.core.context.GlobalContext
import splitties.init.appCtx
import java.util.concurrent.locks.LockSupport
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

/**
 * 源验证
 */
object SourceVerificationHelp {

    // 只做短间隔轮询：等待用户验证时也能及时响应协程取消，避免停止搜索后线程卡死。
    private const val WAIT_INTERVAL_NANOS = 100_000_000L

    private val otherSettingsGateway by lazy {
        GlobalContext.get().get<OtherSettingsGateway>()
    }

    private val isBrowserBlocked: Boolean
        get() = otherSettingsGateway.currentSettings.blockSourceBrowser

    private fun notifyInteractionBlocked(source: BaseSource, quiet: Boolean) {
        AppLog.putDebug("已阻止书源「${source.getTag()}」弹出内置浏览器或验证窗口")
        if (!quiet) {
            appCtx.toastOnUi(R.string.block_source_browser_error)
        }
    }

    private fun blockedError(): String = appCtx.getString(R.string.block_source_browser_error)

    private fun hasNoInteraction(coroutineContext: CoroutineContext): Boolean =
        coroutineContext[NoSourceInteractionKey] != null

    private fun getVerificationResultKey(source: BaseSource) =
        getVerificationResultKey(source.getKey())

    private fun getVerificationResultKey(sourceKey: String) = "${sourceKey}_verificationResult"

    /**
     * 获取书源验证结果
     * 图片验证码 防爬 滑动验证码 点击字符 等等
     */
    fun getVerificationResult(
        source: BaseSource?,
        url: String,
        title: String,
        useBrowser: Boolean,
        refetchAfterSuccess: Boolean = true,
        html: String? = null,
        coroutineContext: CoroutineContext = EmptyCoroutineContext,
    ): Pair<String, String> {
        source
            ?: throw NoStackTraceException("getVerificationResult parameter source cannot be null")
        require(url.length < 64 * 1024) { "getVerificationResult parameter url too long" }

        val noInteraction = hasNoInteraction(coroutineContext)
        if (noInteraction || isBrowserBlocked) {
            notifyInteractionBlocked(source, quiet = noInteraction)
            throw NoStackTraceException(blockedError())
        }
        check(!isMainThread) { "getVerificationResult must be called on a background thread" }
        return awaitVerificationResult(
            source = source,
            url = url,
            title = title,
            useBrowser = useBrowser,
            refetchAfterSuccess = refetchAfterSuccess,
            html = html,
            coroutineContext = coroutineContext,
        )
    }

    private fun awaitVerificationResult(
        source: BaseSource,
        url: String,
        title: String,
        useBrowser: Boolean,
        refetchAfterSuccess: Boolean,
        html: String?,
        coroutineContext: CoroutineContext,
    ): Pair<String, String> {
        coroutineContext.ensureActive()
        clearResult(source.getKey())

        if (!useBrowser) {
            appCtx.startActivity<VerificationCodeActivity> {
                putExtra("imageUrl", url)
                putExtra("sourceOrigin", source.getKey())
                putExtra("sourceName", source.getTag())
                putExtra("sourceType", source.getSourceType())
                IntentData.put(getVerificationResultKey(source), Thread.currentThread())
            }
        } else {
            startBrowserInternal(source, url, title, true, refetchAfterSuccess, html)
        }

        var waitUserInput = false
        while (getResult(source.getKey()) == null) {
            coroutineContext.ensureActive()
            if (!waitUserInput && html == null) {
                AppLog.putDebug("等待返回验证结果...")
                waitUserInput = true
            }
            LockSupport.parkNanos(this, WAIT_INTERVAL_NANOS)
        }
        val result = getResult(source.getKey()) ?: throw NoStackTraceException("验证结果为空")
        clearResult(source.getKey())
        if (result.second.isEmpty()) throw NoStackTraceException("验证结果为空")
        return result
    }

    /**
     * 启动内置浏览器
     * @param saveResult 保存网页源代码到数据库
     */
    fun startBrowser(
        source: BaseSource?,
        url: String,
        title: String,
        saveResult: Boolean? = false,
        refetchAfterSuccess: Boolean? = true,
        html: String? = null,
        coroutineContext: CoroutineContext = EmptyCoroutineContext,
    ) {
        source ?: throw NoStackTraceException("startBrowser parameter source cannot be null")
        require(url.length < 64 * 1024) { "startBrowser parameter url too long" }

        if (hasNoInteraction(coroutineContext)) {
            notifyInteractionBlocked(source, quiet = true)
            throw NoStackTraceException(blockedError())
        }
        if (isBrowserBlocked) {
            notifyInteractionBlocked(source, quiet = false)
            return
        }
        startBrowserInternal(source, url, title, saveResult, refetchAfterSuccess, html)
    }

    private fun startBrowserInternal(
        source: BaseSource,
        url: String,
        title: String,
        saveResult: Boolean?,
        refetchAfterSuccess: Boolean?,
        html: String?,
    ) {
        IntentData.put(getVerificationResultKey(source), Thread.currentThread())
        appCtx.startActivity(
            MainActivity.createWebViewIntent(
                appCtx, title, url, source.getKey(), source.getTag(), source.getSourceType(),
                saveResult == true, refetchAfterSuccess != false, html,
            )
        )
    }

    fun checkResult(sourceKey: String) {
        getResult(sourceKey) ?: setResult(sourceKey, "")
        val thread = IntentData.get<Thread>(getVerificationResultKey(sourceKey))
        LockSupport.unpark(thread)
    }

    fun setResult(sourceKey: String, result: String, url: String = "") {
        CacheManager.putMemory(getVerificationResultKey(sourceKey), (url to result))
    }

    fun getResult(sourceKey: String): Pair<String, String>? {
        val pair = CacheManager.getFromMemory(getVerificationResultKey(sourceKey)) as? Pair<*, *>
            ?: return null
        if (pair.first is String && pair.second is String) {
            return pair.first as String to pair.second as String
        }
        return null
    }

    fun clearResult(sourceKey: String) {
        CacheManager.delete(getVerificationResultKey(sourceKey))
    }
}

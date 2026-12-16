package io.legado.app.help.source

import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.CoroutineContext

/**
 * 批量/后台搜索标记：期间书源不得弹出内置浏览器、验证码窗口，也不得阻塞等待人工操作。
 */
object NoSourceInteractionKey : CoroutineContext.Key<NoSourceInteraction>

object NoSourceInteraction : AbstractCoroutineContextElement(NoSourceInteractionKey)

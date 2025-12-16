package im.cheng.harper

import com.intellij.DynamicBundle
import org.jetbrains.annotations.NonNls
import org.jetbrains.annotations.PropertyKey


@NonNls
const val MESSAGE_BUNDLE = "messages.MessageBundle"

object HarperBundle : DynamicBundle(MESSAGE_BUNDLE) {
    @JvmStatic
    fun message(@PropertyKey(resourceBundle = MESSAGE_BUNDLE) key: String, vararg params: Any): String {
        return getMessage(key, *params)
    }

    @Suppress("SpreadOperator", "unused")
    @JvmStatic
    fun messagePointer(@PropertyKey(resourceBundle = MESSAGE_BUNDLE) key: String, vararg params: Any) =
        getLazyMessage(key, *params)
}
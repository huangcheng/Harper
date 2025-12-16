package im.cheng.harper.ui

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.options.UiDslUnnamedConfigurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.NlsContexts
import com.intellij.ui.dsl.builder.Panel
import im.cheng.harper.HarperBundle
import im.cheng.harper.lsp.HarperServiceSettings

class HarperSettingsConfigurable(val project: Project) : UiDslUnnamedConfigurable.Simple(), Configurable {
    private val settings = HarperServiceSettings.getInstance(project)

    override fun getDisplayName(): @NlsContexts.ConfigurableName String =
        HarperBundle.message("harper.settings.configurable.title")

    override fun Panel.createContent() {
        TODO("Not yet implemented")
    }
}
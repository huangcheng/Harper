package im.cheng.harper.lsp

import com.intellij.openapi.components.*
import com.intellij.openapi.project.Project

class HarperServiceState : BaseState() {
    var serviceMode by enum(HarperServiceMode.ENABLED)
    var lspServerPackageName by string("im.cheng.harper")
}

enum class HarperServiceMode {
    ENABLED,
    DISABLED
}

@Service(Service.Level.PROJECT)
@State(name = "HarperServiceSettings", storages = [Storage(StoragePathMacros.WORKSPACE_FILE)])
class HarperServiceSettings(val project: Project) : SimplePersistentStateComponent<HarperServiceState>(
    HarperServiceState()
) {
    var serviceMode
        get() = state.serviceMode
        set(value) {
            val changed = state.serviceMode != value
            state.serviceMode = value

            if (changed) {
                restartHarperServerAsync(project)
            }
        }

    companion object {
        fun getInstance(project: Project): HarperServiceSettings = project.service()
    }
}
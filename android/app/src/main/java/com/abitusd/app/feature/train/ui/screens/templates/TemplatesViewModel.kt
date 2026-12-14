package com.abitusd.app.feature.train.ui.screens.templates

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.feature.train.data.TemplateInstaller
import com.abitusd.app.feature.train.data.TemplatePreviewLoader
import com.abitusd.app.feature.train.domain.PlanTemplate
import com.abitusd.app.feature.train.domain.TemplatePreview
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The open preview of a template, if any. */
data class OpenTemplate(
    val preview: TemplatePreview,
    val alreadyCreated: Boolean,
    val creating: Boolean = false,
)

/** Templates screen: preview first, create only on confirmation. */
@HiltViewModel
class TemplatesViewModel
    @Inject
    constructor(
        private val loader: TemplatePreviewLoader,
        private val installer: TemplateInstaller,
    ) : ViewModel() {
        private val mutableOpen = MutableStateFlow<OpenTemplate?>(null)
        val open: StateFlow<OpenTemplate?> = mutableOpen.asStateFlow()

        private val mutableMessage = MutableStateFlow<Int?>(null)

        @get:StringRes
        val message: StateFlow<Int?> = mutableMessage.asStateFlow()

        fun show(template: PlanTemplate) {
            mutableMessage.value = null
            viewModelScope.launch {
                mutableOpen.value = OpenTemplate(loader.preview(template), loader.alreadyCreated(template))
            }
        }

        fun dismiss() {
            mutableOpen.value = null
        }

        fun create() {
            val current = mutableOpen.value?.takeUnless { it.creating } ?: return
            mutableOpen.value = current.copy(creating = true)
            viewModelScope.launch {
                val ok = installer.install(current.preview.template)
                mutableMessage.value = if (ok) R.string.train_template_done else R.string.train_template_needs_catalog
                mutableOpen.value = null
            }
        }
    }

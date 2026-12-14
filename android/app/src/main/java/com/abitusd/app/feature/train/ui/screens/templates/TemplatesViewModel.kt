package com.abitusd.app.feature.train.ui.screens.templates

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.feature.train.data.StrengthPlanner
import com.abitusd.app.feature.train.data.TemplateInstaller
import com.abitusd.app.feature.train.data.TemplatePreviewLoader
import com.abitusd.app.feature.train.domain.PlanTemplate
import com.abitusd.app.feature.train.domain.StrengthPlan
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
    /** Declared limitation or injury: warn before creating. */
    val care: Boolean = false,
    /** Exercises the profile's equipment cannot do. */
    val missing: Int = 0,
    val adapted: Boolean = false,
    /** Own plan with nothing that trains pulling. */
    val noPull: Boolean = false,
    /** Some of its days already have a routine; those are created without a day. */
    val daysTaken: Boolean = false,
)

/** Templates screen: preview first, create only on confirmation. */
@HiltViewModel
class TemplatesViewModel
    @Inject
    constructor(
        private val loader: TemplatePreviewLoader,
        private val installer: TemplateInstaller,
        private val planner: StrengthPlanner,
    ) : ViewModel() {
        private val mutableNeedsProfile = MutableStateFlow(false)
        val needsProfile: StateFlow<Boolean> = mutableNeedsProfile.asStateFlow()
        private val mutableOpen = MutableStateFlow<OpenTemplate?>(null)
        val open: StateFlow<OpenTemplate?> = mutableOpen.asStateFlow()

        private val mutableMessage = MutableStateFlow<Int?>(null)

        @get:StringRes
        val message: StateFlow<Int?> = mutableMessage.asStateFlow()

        fun show(template: PlanTemplate) {
            mutableMessage.value = null
            viewModelScope.launch {
                val profile = planner.profile()
                mutableOpen.value = opened(template, missing = planner.missing(template, profile))
            }
        }

        /** The plan built from the profile, or the notice to complete it. */
        fun showOwn() {
            mutableMessage.value = null
            viewModelScope.launch {
                val profile = planner.profile()
                if (!planner.complete(profile)) {
                    mutableNeedsProfile.value = true
                    return@launch
                }
                val plan = planner.build(profile)
                if (plan == null) {
                    mutableMessage.value = R.string.train_template_needs_catalog
                } else {
                    mutableOpen.value =
                        opened(plan, care = planner.needsCare(profile)).copy(noPull = !StrengthPlan.pulls(plan))
                }
            }
        }

        fun adapt() {
            val current = mutableOpen.value ?: return
            viewModelScope.launch {
                val profile = planner.profile()
                val template = planner.adapt(current.preview.template, profile)
                if (template == null) {
                    mutableMessage.value = R.string.tpl_adapt_none
                    mutableOpen.value = null
                    return@launch
                }
                mutableOpen.value = opened(template, care = planner.needsCare(profile), adapted = true)
            }
        }

        fun dismissProfile() {
            mutableNeedsProfile.value = false
        }

        private suspend fun opened(
            template: PlanTemplate,
            care: Boolean = false,
            missing: Int = 0,
            adapted: Boolean = false,
        ) = OpenTemplate(
            loader.preview(template),
            loader.alreadyCreated(template),
            care = care,
            missing = missing,
            adapted = adapted,
            daysTaken = daysTaken(template),
        )

        private suspend fun daysTaken(template: PlanTemplate): Boolean {
            if (template.weeks > 0) return false
            val busy = installer.busyDays()
            return template.schedule.any { (day, _) -> busy and (1 shl day) != 0 }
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

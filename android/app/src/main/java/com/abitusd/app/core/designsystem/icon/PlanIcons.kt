package com.abitusd.app.core.designsystem.icon

import androidx.annotation.DrawableRes
import com.abitusd.app.R

/**
 * Semantic icons of the Entrenar front page (routine templates and import), same source and
 * weight as [AppIcons] (Material Symbols Outlined, weight 400, 24 dp). Kept apart only because
 * AppIcons is at the 150-line limit; screens use these names, never drawable files.
 */
object PlanIcons {
    @DrawableRes val Templates = R.drawable.ic_library_add

    @DrawableRes val Import = R.drawable.ic_upload_file
}

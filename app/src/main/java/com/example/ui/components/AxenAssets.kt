package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.MuscleGroup

/**
 * Central visual asset registry mapping all 59+ generated editorial studio photography assets
 * to exercises, muscle categories, workout programs, featured cards, and screen banners.
 */
object AxenAssets {

    @DrawableRes val authHero: Int = R.drawable.img_auth_hero_1797490046862
    @DrawableRes val onboardingHero: Int = R.drawable.img_onboarding_hero_1797490086607
    @DrawableRes val profileAvatar: Int = R.drawable.img_profile_avatar_1797490086858
    @DrawableRes val aiLabBanner: Int = R.drawable.img_ai_lab_banner_1797490087346
    @DrawableRes val progressBanner: Int = R.drawable.img_progress_banner_1797490085950
    @DrawableRes val defaultHero: Int = R.drawable.img_axen_hero_1797309804881

    // Pastel Lime-Cream Editorial Featured Cards (Reference 1 "Upcoming training" style)
    @DrawableRes val featuredUpperCard: Int = R.drawable.img_featured_upper_card_1797490086374
    @DrawableRes val featuredLowerCard: Int = R.drawable.img_featured_lower_card_1797490087634
    @DrawableRes val featuredFullCard: Int = R.drawable.img_featured_full_card_1797490118979

    // Wide Editorial Program Covers (Reference 2 "Plan Overview" & Workout Preview style)
    @DrawableRes val progUpper: Int = R.drawable.img_prog_upper_1797489978188
    @DrawableRes val progLower: Int = R.drawable.img_prog_lower_1797489975974
    @DrawableRes val progFull: Int = R.drawable.img_prog_full_1797490013282
    @DrawableRes val progPush: Int = R.drawable.img_prog_push_1797490011628
    @DrawableRes val progPull: Int = R.drawable.img_prog_pull_1797490012005
    @DrawableRes val progCore: Int = R.drawable.img_prog_core_1797490013378
    @DrawableRes val progHypertrophy: Int = R.drawable.img_prog_hypertrophy_1797490013766
    @DrawableRes val progFree: Int = R.drawable.img_prog_free_1797490015492

    private val exerciseDrawables: Map<String, Int> = mapOf(
        // Chest (6)
        "barbell_bench_press" to R.drawable.img_ex_bench_press_1797489810507,
        "incline_dumbbell_press" to R.drawable.img_ex_incline_press_1797489823079,
        "cable_chest_fly" to R.drawable.img_ex_cable_fly_1797489814999,
        "chest_press_machine" to R.drawable.img_ex_machine_chest_1797489812156,
        "push_up" to R.drawable.img_ex_push_up_1797489811828,
        "dip_parallel_bar" to R.drawable.img_ex_parallel_dips_1797489813396,

        // Back (6)
        "barbell_bent_over_row" to R.drawable.img_ex_barbell_row_1797489843317,
        "lat_pulldown" to R.drawable.img_ex_lat_pulldown_1797489843543,
        "seated_cable_row" to R.drawable.img_ex_cable_row_1797489843781,
        "single_arm_dumbbell_row" to R.drawable.img_ex_db_row_1797489845398,
        "pull_up" to R.drawable.img_ex_pull_up_1797489845521,
        "chest_supported_row" to R.drawable.img_ex_chest_row_1797489847773,

        // Shoulders (4)
        "overhead_barbell_press" to R.drawable.img_ex_ohp_barbell_1797489846803,
        "seated_dumbbell_shoulder_press" to R.drawable.img_ex_db_press_1797489849405,
        "dumbbell_lateral_raise" to R.drawable.img_ex_lateral_raise_1797489872963,
        "cable_face_pull" to R.drawable.img_ex_face_pull_1797489881241,

        // Legs (10)
        "barbell_back_squat" to R.drawable.img_ex_back_squat_1797489880472,
        "romanian_deadlift" to R.drawable.img_ex_rdl_barbell_1797489875260,
        "conventional_deadlift" to R.drawable.img_ex_deadlift_1797489877165,
        "leg_press_machine" to R.drawable.img_ex_leg_press_1797489878111,
        "bulgarian_split_squat" to R.drawable.img_ex_split_squat_1797489882783,
        "leg_curl_machine" to R.drawable.img_ex_leg_curl_1797489876887,
        "leg_extension_machine" to R.drawable.img_ex_leg_extension_1797489928162,
        "standing_calf_raise" to R.drawable.img_ex_calf_raise_1797489931409,
        "goblet_squat" to R.drawable.img_ex_goblet_squat_1797489932909,
        "hip_thrust_barbell" to R.drawable.img_ex_hip_thrust_1797489931479,

        // Arms (4)
        "barbell_bicep_curl" to R.drawable.img_ex_bicep_curl_1797489932709,
        "dumbbell_hammer_curl" to R.drawable.img_ex_hammer_curl_1797489932468,
        "cable_tricep_pushdown" to R.drawable.img_ex_tricep_pushdown_1797489932262,
        "overhead_tricep_extension" to R.drawable.img_ex_tricep_overhead_1797489933463,

        // Core (4)
        "cable_crunch" to R.drawable.img_ex_cable_crunch_1797489971475,
        "hanging_leg_raise" to R.drawable.img_ex_leg_raise_1797489971520,
        "plank_hold" to R.drawable.img_ex_plank_hold_1797489970492,
        "pallof_press" to R.drawable.img_ex_pallof_press_1797489972288,

        // Full Body (2)
        "kettlebell_swing" to R.drawable.img_ex_kb_swing_1797489974698,
        "farmer_carry" to R.drawable.img_ex_farmer_carry_1797489987265
    )

    @DrawableRes
    fun exerciseImage(exerciseId: String, muscleGroup: String? = null): Int {
        exerciseDrawables[exerciseId]?.let { return it }
        return muscleGroupImage(MuscleGroup.fromRaw(muscleGroup))
    }

    @DrawableRes
    fun muscleGroupImage(muscle: MuscleGroup): Int = when (muscle) {
        MuscleGroup.CHEST -> R.drawable.img_muscle_chest_1797490013327
        MuscleGroup.BACK -> R.drawable.img_muscle_back_1797490014746
        MuscleGroup.SHOULDERS -> R.drawable.img_muscle_shoulders_1797490043235
        MuscleGroup.LEGS -> R.drawable.img_muscle_legs_1797490043844
        MuscleGroup.ARMS -> R.drawable.img_muscle_arms_1797490048917
        MuscleGroup.CORE -> R.drawable.img_muscle_core_1797490046103
        MuscleGroup.FULL_BODY -> R.drawable.img_muscle_full_1797490045417
    }

    @DrawableRes
    fun programCover(title: String, index: Int = 0): Int {
        val lower = title.lowercase()
        return when {
            "upper" in lower || "atas" in lower -> progUpper
            "lower" in lower || "kaki" in lower || "leg" in lower -> progLower
            "full" in lower || "seluruh" in lower -> progFull
            "push" in lower || "dada" in lower || "bahu" in lower -> progPush
            "pull" in lower || "punggung" in lower || "back" in lower -> progPull
            "core" in lower || "perut" in lower || "abs" in lower -> progCore
            "hipertrofi" in lower || "otot" in lower || "hypertrophy" in lower -> progHypertrophy
            "bebas" in lower -> progFree
            else -> listOf(progUpper, progLower, progFull, progPush, progPull, progHypertrophy, progCore, progFree)[index.mod(8)]
        }
    }

    @DrawableRes
    fun featuredCardImage(index: Int): Int =
        listOf(featuredUpperCard, featuredLowerCard, featuredFullCard)[index.mod(3)]
}

@Composable
fun AxenPhoto(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center
) {
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        alignment = alignment
    )
}

package com.example.data.catalog

import com.example.data.model.EquipmentType
import com.example.data.model.ExerciseDefinition
import com.example.data.model.MovementPattern
import com.example.data.model.MuscleGroup
import com.example.data.model.TemplateExercise

object ExerciseCatalog {

    val builtInExercises: List<ExerciseDefinition> = listOf(
        // CHEST
        ExerciseDefinition(
            id = "barbell_bench_press",
            name = "Barbell Bench Press",
            aliases = listOf("Flat Bench", "Bench Press"),
            primaryMuscle = MuscleGroup.CHEST.name,
            secondaryMuscles = listOf(MuscleGroup.SHOULDERS.name, MuscleGroup.ARMS.name),
            equipment = EquipmentType.BARBELL.name,
            movementPattern = MovementPattern.PUSH.name,
            description = "Berbaring stabil di bangku datar, tarik belikat ke belakang, turunkan barbel terkontrol ke dada bagian bawah lalu dorong kembali ke atas."
        ),
        ExerciseDefinition(
            id = "incline_dumbbell_press",
            name = "Incline Dumbbell Press",
            aliases = listOf("Incline DB Press"),
            primaryMuscle = MuscleGroup.CHEST.name,
            secondaryMuscles = listOf(MuscleGroup.SHOULDERS.name, MuscleGroup.ARMS.name),
            equipment = EquipmentType.DUMBBELL.name,
            movementPattern = MovementPattern.PUSH.name,
            description = "Atur bangku pada sudut 30 derajat. Turunkan dumbel di samping dada atas dengan siku sekitar 45 derajat lalu dorong lurus ke atas."
        ),
        ExerciseDefinition(
            id = "cable_chest_fly",
            name = "Cable Chest Fly",
            aliases = listOf("Cable Crossover", "Pec Fly"),
            primaryMuscle = MuscleGroup.CHEST.name,
            secondaryMuscles = listOf(MuscleGroup.SHOULDERS.name),
            equipment = EquipmentType.CABLE.name,
            movementPattern = MovementPattern.ISOLATION.name,
            description = "Berdiri stabil di antara menara kabel dengan siku sedikit menekuk. Pertemukan kedua tangan di depan dada sambil menjaga bahu tetap tenang."
        ),
        ExerciseDefinition(
            id = "chest_press_machine",
            name = "Machine Chest Press",
            aliases = listOf("Seated Chest Press"),
            primaryMuscle = MuscleGroup.CHEST.name,
            secondaryMuscles = listOf(MuscleGroup.ARMS.name),
            equipment = EquipmentType.MACHINE.name,
            movementPattern = MovementPattern.PUSH.name,
            description = "Sesuaikan tinggi kursi agar pegangan sejajar dada tengah. Dorong ke depan dengan ritme terkontrol tanpa mengangkat punggung atas."
        ),
        ExerciseDefinition(
            id = "push_up",
            name = "Push-Up",
            aliases = listOf("Pushup"),
            primaryMuscle = MuscleGroup.CHEST.name,
            secondaryMuscles = listOf(MuscleGroup.CORE.name, MuscleGroup.ARMS.name),
            equipment = EquipmentType.BODYWEIGHT.name,
            movementPattern = MovementPattern.PUSH.name,
            description = "Pertahankan garis tubuh lurus dari kepala hingga tumit. Turunkan dada mendekati lantai lalu dorong kembali hingga lengan lurus."
        ),

        // BACK
        ExerciseDefinition(
            id = "barbell_bent_over_row",
            name = "Barbell Bent-Over Row",
            aliases = listOf("Barbell Row", "Pendlay Row"),
            primaryMuscle = MuscleGroup.BACK.name,
            secondaryMuscles = listOf(MuscleGroup.ARMS.name, MuscleGroup.CORE.name),
            equipment = EquipmentType.BARBELL.name,
            movementPattern = MovementPattern.PULL.name,
            description = "Condongkan tubuh dari pinggul dengan punggung netral. Tarik barbel ke arah perut bagian bawah sambil meremas tulang belikat."
        ),
        ExerciseDefinition(
            id = "lat_pulldown",
            name = "Lat Pulldown",
            aliases = listOf("Wide Grip Pulldown"),
            primaryMuscle = MuscleGroup.BACK.name,
            secondaryMuscles = listOf(MuscleGroup.ARMS.name),
            equipment = EquipmentType.CABLE.name,
            movementPattern = MovementPattern.PULL.name,
            description = "Kunci paha di bawah bantalan, pegang palang sedikit lebih lebar dari bahu, lalu tarik ke dada atas dengan mengarahkan siku ke bawah."
        ),
        ExerciseDefinition(
            id = "seated_cable_row",
            name = "Seated Cable Row",
            aliases = listOf("Cable Row"),
            primaryMuscle = MuscleGroup.BACK.name,
            secondaryMuscles = listOf(MuscleGroup.ARMS.name),
            equipment = EquipmentType.CABLE.name,
            movementPattern = MovementPattern.PULL.name,
            description = "Duduk tegak dengan lutut sedikit menekuk. Tarik pegangan ke arah pusar sambil menjaga tubuh tetap stabil tanpa mengayun berlebihan."
        ),
        ExerciseDefinition(
            id = "single_arm_dumbbell_row",
            name = "Single-Arm Dumbbell Row",
            aliases = listOf("One Arm Row", "DB Row"),
            primaryMuscle = MuscleGroup.BACK.name,
            secondaryMuscles = listOf(MuscleGroup.ARMS.name, MuscleGroup.CORE.name),
            equipment = EquipmentType.DUMBBELL.name,
            movementPattern = MovementPattern.PULL.name,
            description = "Topang satu tangan di bangku dengan punggung datar. Tarik dumbel menuju pinggul dengan siku dekat ke samping tubuh."
        ),
        ExerciseDefinition(
            id = "pull_up",
            name = "Pull-Up",
            aliases = listOf("Chin-Up"),
            primaryMuscle = MuscleGroup.BACK.name,
            secondaryMuscles = listOf(MuscleGroup.ARMS.name, MuscleGroup.CORE.name),
            equipment = EquipmentType.BODYWEIGHT.name,
            movementPattern = MovementPattern.PULL.name,
            description = "Bergantung penuh dengan bahu aktif, lalu tarik dada menuju palang hingga dagu melewati palang dan turunkan secara perlahan."
        ),

        // SHOULDERS
        ExerciseDefinition(
            id = "overhead_barbell_press",
            name = "Overhead Barbell Press",
            aliases = listOf("OHP", "Military Press"),
            primaryMuscle = MuscleGroup.SHOULDERS.name,
            secondaryMuscles = listOf(MuscleGroup.ARMS.name, MuscleGroup.CORE.name),
            equipment = EquipmentType.BARBELL.name,
            movementPattern = MovementPattern.PUSH.name,
            description = "Berdiri stabil dengan perut dan glute dikencangkan. Dorong barbel dari bahu depan lurus ke atas kepala tanpa melengkungkan punggung bawah."
        ),
        ExerciseDefinition(
            id = "seated_dumbbell_shoulder_press",
            name = "Seated Dumbbell Shoulder Press",
            aliases = listOf("DB Shoulder Press"),
            primaryMuscle = MuscleGroup.SHOULDERS.name,
            secondaryMuscles = listOf(MuscleGroup.ARMS.name),
            equipment = EquipmentType.DUMBBELL.name,
            movementPattern = MovementPattern.PUSH.name,
            description = "Duduk bersandar pada bangku tegak. Dorong kedua dumbel dari sejajar telinga ke atas dengan jalur terkontrol."
        ),
        ExerciseDefinition(
            id = "dumbbell_lateral_raise",
            name = "Dumbbell Lateral Raise",
            aliases = listOf("Side Raise", "Lateral Raise"),
            primaryMuscle = MuscleGroup.SHOULDERS.name,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.DUMBBELL.name,
            movementPattern = MovementPattern.ISOLATION.name,
            description = "Angkat dumbel ke samping hingga sejajar bahu dengan siku sedikit menekuk, lalu turunkan perlahan untuk menjaga ketegangan bahu samping."
        ),
        ExerciseDefinition(
            id = "cable_face_pull",
            name = "Cable Face Pull",
            aliases = listOf("Face Pull", "Rear Delt Pull"),
            primaryMuscle = MuscleGroup.SHOULDERS.name,
            secondaryMuscles = listOf(MuscleGroup.BACK.name),
            equipment = EquipmentType.CABLE.name,
            movementPattern = MovementPattern.PULL.name,
            description = "Gunakan tali setinggi wajah, tarik ke arah dahi sambil membuka siku ke luar untuk melatih bahu belakang dan stabilitas belikat."
        ),

        // LEGS
        ExerciseDefinition(
            id = "barbell_back_squat",
            name = "Barbell Back Squat",
            aliases = listOf("Back Squat", "Squat"),
            primaryMuscle = MuscleGroup.LEGS.name,
            secondaryMuscles = listOf(MuscleGroup.CORE.name),
            equipment = EquipmentType.BARBELL.name,
            movementPattern = MovementPattern.SQUAT.name,
            description = "Letakkan barbel di punggung atas, jaga dada tegak dan inti tubuh stabil. Turunkan pinggul dengan terkontrol lalu dorong lantai untuk berdiri."
        ),
        ExerciseDefinition(
            id = "romanian_deadlift",
            name = "Romanian Deadlift",
            aliases = listOf("RDL", "Barbell RDL"),
            primaryMuscle = MuscleGroup.LEGS.name,
            secondaryMuscles = listOf(MuscleGroup.BACK.name, MuscleGroup.CORE.name),
            equipment = EquipmentType.BARBELL.name,
            movementPattern = MovementPattern.HINGE.name,
            description = "Dorong pinggul ke belakang dengan lutut sedikit menekuk dan barbel rapat ke paha. Rasakan regangan hamstring lalu kembali tegak."
        ),
        ExerciseDefinition(
            id = "conventional_deadlift",
            name = "Conventional Deadlift",
            aliases = listOf("Deadlift"),
            primaryMuscle = MuscleGroup.LEGS.name,
            secondaryMuscles = listOf(MuscleGroup.BACK.name, MuscleGroup.CORE.name),
            equipment = EquipmentType.BARBELL.name,
            movementPattern = MovementPattern.HINGE.name,
            description = "Posisikan barbel di tengah telapak kaki, kunci punggung netral, lalu angkat beban dengan mendorong kaki ke lantai hingga pinggul lurus."
        ),
        ExerciseDefinition(
            id = "leg_press_machine",
            name = "Leg Press",
            aliases = listOf("45 Degree Leg Press"),
            primaryMuscle = MuscleGroup.LEGS.name,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.MACHINE.name,
            movementPattern = MovementPattern.SQUAT.name,
            description = "Tempatkan kaki selebar bahu di pelat mesin. Turunkan beban hingga lutut nyaman tertekuk tanpa mengangkat punggung bawah dari bantalan."
        ),
        ExerciseDefinition(
            id = "bulgarian_split_squat",
            name = "Bulgarian Split Squat",
            aliases = listOf("Split Squat", "Single Leg Squat"),
            primaryMuscle = MuscleGroup.LEGS.name,
            secondaryMuscles = listOf(MuscleGroup.CORE.name),
            equipment = EquipmentType.DUMBBELL.name,
            movementPattern = MovementPattern.SQUAT.name,
            description = "Letakkan punggung kaki belakang di bangku. Turunkan pinggul lurus ke bawah dengan fokus pada kestabilan kaki depan."
        ),
        ExerciseDefinition(
            id = "leg_curl_machine",
            name = "Seated / Lying Leg Curl",
            aliases = listOf("Hamstring Curl"),
            primaryMuscle = MuscleGroup.LEGS.name,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.MACHINE.name,
            movementPattern = MovementPattern.ISOLATION.name,
            description = "Tekuk lutut penuh melawan bantalan mesin untuk melatih hamstring, tahan sejenak, lalu kembalikan secara perlahan."
        ),
        ExerciseDefinition(
            id = "leg_extension_machine",
            name = "Leg Extension",
            aliases = listOf("Quad Extension"),
            primaryMuscle = MuscleGroup.LEGS.name,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.MACHINE.name,
            movementPattern = MovementPattern.ISOLATION.name,
            description = "Duduk stabil dengan punggung menempel bantalan. Luruskan lutut secara terkontrol untuk menargetkan paha depan."
        ),
        ExerciseDefinition(
            id = "standing_calf_raise",
            name = "Standing Calf Raise",
            aliases = listOf("Calf Raise"),
            primaryMuscle = MuscleGroup.LEGS.name,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.MACHINE.name,
            movementPattern = MovementPattern.ISOLATION.name,
            description = "Berdiri di ujung pijakan, turunkan tumit penuh untuk regangan betis, lalu angkat setinggi mungkin dengan jeda singkat di puncak."
        ),
        ExerciseDefinition(
            id = "goblet_squat",
            name = "Goblet Squat",
            aliases = listOf("Dumbbell Squat"),
            primaryMuscle = MuscleGroup.LEGS.name,
            secondaryMuscles = listOf(MuscleGroup.CORE.name),
            equipment = EquipmentType.DUMBBELL.name,
            movementPattern = MovementPattern.SQUAT.name,
            description = "Pegang satu dumbel atau kettlebell vertikal di depan dada. Lakukan squat dengan tubuh tegak dan lutut mengikuti arah jari kaki."
        ),

        // ARMS
        ExerciseDefinition(
            id = "barbell_bicep_curl",
            name = "Barbell Bicep Curl",
            aliases = listOf("EZ Bar Curl", "Bicep Curl"),
            primaryMuscle = MuscleGroup.ARMS.name,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.BARBELL.name,
            movementPattern = MovementPattern.ISOLATION.name,
            description = "Jaga siku tetap di sisi tubuh, tekuk lengan membawa barbel ke atas lalu turunkan perlahan tanpa mengayun punggung."
        ),
        ExerciseDefinition(
            id = "dumbbell_hammer_curl",
            name = "Dumbbell Hammer Curl",
            aliases = listOf("Hammer Curl"),
            primaryMuscle = MuscleGroup.ARMS.name,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.DUMBBELL.name,
            movementPattern = MovementPattern.ISOLATION.name,
            description = "Pegang dumbel dengan telapak tangan saling berhadapan. Angkat secara terkontrol untuk melatih bicep dan lengan bawah."
        ),
        ExerciseDefinition(
            id = "cable_tricep_pushdown",
            name = "Cable Tricep Pushdown",
            aliases = listOf("Rope Pushdown", "Tricep Pressdown"),
            primaryMuscle = MuscleGroup.ARMS.name,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.CABLE.name,
            movementPattern = MovementPattern.ISOLATION.name,
            description = "Kunci siku di samping rusuk lalu dorong tali atau palang lurus ke bawah hingga lengan terentang penuh."
        ),
        ExerciseDefinition(
            id = "overhead_tricep_extension",
            name = "Overhead Tricep Extension",
            aliases = listOf("Cable Overhead Extension", "French Press"),
            primaryMuscle = MuscleGroup.ARMS.name,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.CABLE.name,
            movementPattern = MovementPattern.ISOLATION.name,
            description = "Luruskan lengan ke atas atau diagonal ke depan dari belakang kepala dengan menjaga posisi siku tetap stabil."
        ),

        // CORE
        ExerciseDefinition(
            id = "cable_crunch",
            name = "Kneeling Cable Crunch",
            aliases = listOf("Cable Crunch"),
            primaryMuscle = MuscleGroup.CORE.name,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.CABLE.name,
            movementPattern = MovementPattern.CORE.name,
            description = "Berlutut memegang tali di samping kepala, tekuk tulang belakang bagian atas ke arah panggul dengan pinggul tetap diam."
        ),
        ExerciseDefinition(
            id = "hanging_leg_raise",
            name = "Hanging Leg Raise",
            aliases = listOf("Hanging Knee Raise"),
            primaryMuscle = MuscleGroup.CORE.name,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.BODYWEIGHT.name,
            movementPattern = MovementPattern.CORE.name,
            description = "Bergantung stabil di palang, angkat lutut atau kaki lurus dengan menggerakkan panggul ke atas secara terkontrol."
        ),
        ExerciseDefinition(
            id = "plank_hold",
            name = "Forearm Plank",
            aliases = listOf("Plank"),
            primaryMuscle = MuscleGroup.CORE.name,
            secondaryMuscles = listOf(MuscleGroup.SHOULDERS.name),
            equipment = EquipmentType.BODYWEIGHT.name,
            movementPattern = MovementPattern.CORE.name,
            description = "Topang tubuh dengan lengan bawah, kencangkan perut dan bokong, jaga punggung tetap rata. Catat durasi dalam repetisi (detik)."
        ),
        ExerciseDefinition(
            id = "pallof_press",
            name = "Cable Pallof Press",
            aliases = listOf("Anti-Rotation Press"),
            primaryMuscle = MuscleGroup.CORE.name,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.CABLE.name,
            movementPattern = MovementPattern.CORE.name,
            description = "Berdiri menyamping dari kabel setinggi dada, dorong pegangan lurus ke depan dan tahan agar tubuh tidak terputar."
        ),

        // FULL BODY
        ExerciseDefinition(
            id = "kettlebell_swing",
            name = "Kettlebell Swing",
            aliases = listOf("KB Swing"),
            primaryMuscle = MuscleGroup.FULL_BODY.name,
            secondaryMuscles = listOf(MuscleGroup.LEGS.name, MuscleGroup.CORE.name),
            equipment = EquipmentType.KETTLEBELL.name,
            movementPattern = MovementPattern.HINGE.name,
            description = "Gunakan dorongan pinggul eksplosif untuk mengayunkan kettlebell setinggi dada sambil menjaga lengan santai dan punggung netral."
        ),
        ExerciseDefinition(
            id = "farmer_carry",
            name = "Farmer's Carry",
            aliases = listOf("Farmer Walk", "Loaded Carry"),
            primaryMuscle = MuscleGroup.FULL_BODY.name,
            secondaryMuscles = listOf(MuscleGroup.CORE.name, MuscleGroup.ARMS.name),
            equipment = EquipmentType.DUMBBELL.name,
            movementPattern = MovementPattern.CARRY.name,
            description = "Pegang beban berat di kedua tangan, tegakkan bahu dan inti tubuh, lalu berjalan dengan langkah stabil dan teratur."
        ),
        ExerciseDefinition(
            id = "hip_thrust_barbell",
            name = "Barbell Hip Thrust",
            aliases = listOf("Hip Thrust", "Glute Bridge"),
            primaryMuscle = MuscleGroup.LEGS.name,
            secondaryMuscles = listOf(MuscleGroup.CORE.name),
            equipment = EquipmentType.BARBELL.name,
            movementPattern = MovementPattern.HINGE.name,
            description = "Sandarkan punggung atas di bangku dengan barbel berbantal di pinggul. Dorong pinggul naik hingga sejajar lutut dan bahu."
        ),
        ExerciseDefinition(
            id = "dip_parallel_bar",
            name = "Parallel Bar Dips",
            aliases = listOf("Chest Dips", "Tricep Dips"),
            primaryMuscle = MuscleGroup.CHEST.name,
            secondaryMuscles = listOf(MuscleGroup.ARMS.name, MuscleGroup.SHOULDERS.name),
            equipment = EquipmentType.BODYWEIGHT.name,
            movementPattern = MovementPattern.PUSH.name,
            description = "Turunkan tubuh di antara palang sejajar hingga lengan atas sejajar lantai lalu dorong kembali ke posisi awal."
        ),
        ExerciseDefinition(
            id = "chest_supported_row",
            name = "Chest-Supported Machine Row",
            aliases = listOf("T-Bar Row", "Machine Row"),
            primaryMuscle = MuscleGroup.BACK.name,
            secondaryMuscles = listOf(MuscleGroup.ARMS.name),
            equipment = EquipmentType.MACHINE.name,
            movementPattern = MovementPattern.PULL.name,
            description = "Tempelkan dada pada bantalan, tarik pegangan ke belakang sambil mengunci tulang belikat tanpa membebani punggung bawah."
        )
    )

    fun findById(id: String, customExercises: List<ExerciseDefinition> = emptyList()): ExerciseDefinition? =
        customExercises.firstOrNull { it.id == id } ?: builtInExercises.firstOrNull { it.id == id }

    data class StarterTemplatePreset(
        val name: String,
        val description: String,
        val scheduledDays: List<String>,
        val exercises: List<TemplateExercise>
    )

    val starterPresets: List<StarterTemplatePreset> = listOf(
        StarterTemplatePreset(
            name = "Upper Body Dasar",
            description = "Dorong dan tarik seimbang untuk tubuh bagian atas.",
            scheduledDays = listOf("SEN", "KAM"),
            exercises = listOf(
                presetExercise("barbell_bench_press", 4, 6, 8, 120),
                presetExercise("barbell_bent_over_row", 4, 8, 10, 120),
                presetExercise("seated_dumbbell_shoulder_press", 3, 8, 10, 90),
                presetExercise("lat_pulldown", 3, 10, 12, 90),
                presetExercise("cable_tricep_pushdown", 3, 10, 12, 60)
            )
        ),
        StarterTemplatePreset(
            name = "Lower Body Kekuatan",
            description = "Pola squat, hinge, dan stabilitas kaki.",
            scheduledDays = listOf("SEL", "JUM"),
            exercises = listOf(
                presetExercise("barbell_back_squat", 4, 5, 8, 150),
                presetExercise("romanian_deadlift", 3, 8, 10, 120),
                presetExercise("leg_press_machine", 3, 10, 12, 90),
                presetExercise("leg_curl_machine", 3, 10, 12, 75),
                presetExercise("standing_calf_raise", 3, 12, 15, 60)
            )
        ),
        StarterTemplatePreset(
            name = "Full Body Efisien",
            description = "Cocok untuk jadwal 3 hari per minggu.",
            scheduledDays = listOf("SEN", "RAB", "JUM"),
            exercises = listOf(
                presetExercise("goblet_squat", 3, 8, 12, 90),
                presetExercise("incline_dumbbell_press", 3, 8, 10, 90),
                presetExercise("seated_cable_row", 3, 10, 12, 90),
                presetExercise("romanian_deadlift", 3, 8, 10, 120),
                presetExercise("dumbbell_lateral_raise", 3, 12, 15, 60)
            )
        )
    )

    private fun presetExercise(
        id: String,
        sets: Long,
        repMin: Long,
        repMax: Long,
        rest: Long
    ): TemplateExercise {
        val def = builtInExercises.first { it.id == id }
        return TemplateExercise(
            exerciseId = def.id,
            exerciseName = def.name,
            muscleGroup = def.primaryMuscle,
            equipment = def.equipment,
            targetSets = sets,
            targetRepMin = repMin,
            targetRepMax = repMax,
            restSeconds = rest,
            notes = ""
        )
    }
}

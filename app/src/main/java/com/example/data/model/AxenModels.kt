package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale
import kotlin.math.roundToInt

enum class ExperienceLevel(val labelId: String, val subtitleId: String) {
    BEGINNER("Pemula", "Baru mulai atau kurang dari 6 bulan rutin"),
    INTERMEDIATE("Menengah", "Sudah konsisten 6 bulan hingga 2 tahun"),
    ADVANCED("Berpengalaman", "Latihan kekuatan terstruktur lebih dari 2 tahun");

    companion object {
        fun fromRaw(raw: String?): ExperienceLevel =
            entries.firstOrNull { it.name == raw } ?: BEGINNER
    }
}

enum class TrainingGoal(val labelId: String, val subtitleId: String) {
    STRENGTH("Kekuatan Umum", "Meningkatkan beban angkatan utama secara bertahap"),
    HYPERTROPHY("Pengembangan Otot", "Volume latihan terukur untuk pertumbuhan otot"),
    GENERAL_FITNESS("Kebugaran Umum", "Menjaga kekuatan fungsional dan daya tahan tubuh"),
    CONSISTENCY("Konsistensi Latihan", "Membangun kebiasaan gym rutin tanpa tekanan"),
    CUSTOM("Tujuan Pribadi", "Tentukan fokus latihan sesuai kebutuhan Anda");

    companion object {
        fun fromRaw(raw: String?): TrainingGoal =
            entries.firstOrNull { it.name == raw } ?: STRENGTH
    }
}

enum class WeightUnit(val symbol: String, val labelId: String) {
    KG("kg", "Kilogram (kg)"),
    LB("lb", "Pound (lb)");

    companion object {
        fun fromRaw(raw: String?): WeightUnit =
            entries.firstOrNull { it.name == raw } ?: KG
    }
}

enum class MuscleGroup(val labelId: String) {
    CHEST("Dada"),
    BACK("Punggung"),
    SHOULDERS("Bahu"),
    ARMS("Lengan"),
    LEGS("Kaki"),
    CORE("Core"),
    FULL_BODY("Seluruh Tubuh");

    companion object {
        fun fromRaw(raw: String?): MuscleGroup =
            entries.firstOrNull { it.name == raw } ?: FULL_BODY
    }
}

enum class EquipmentType(val labelId: String) {
    BARBELL("Barbel"),
    DUMBBELL("Dumbel"),
    MACHINE("Mesin"),
    CABLE("Kabel"),
    BODYWEIGHT("Berat Badan"),
    KETTLEBELL("Kettlebell"),
    OTHER("Lainnya");

    companion object {
        fun fromRaw(raw: String?): EquipmentType =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class MovementPattern(val labelId: String) {
    PUSH("Dorong"),
    PULL("Tarik"),
    SQUAT("Squat"),
    HINGE("Hinge"),
    CARRY("Carry"),
    CORE("Core"),
    ISOLATION("Isolasi");

    companion object {
        fun fromRaw(raw: String?): MovementPattern =
            entries.firstOrNull { it.name == raw } ?: ISOLATION
    }
}

enum class SessionStatus(val labelId: String) {
    ACTIVE("Berlangsung"),
    PAUSED("Dijeda"),
    COMPLETED("Selesai");

    companion object {
        fun fromRaw(raw: String?): SessionStatus =
            entries.firstOrNull { it.name == raw } ?: ACTIVE
    }
}

enum class DayCode(val code: String, val shortLabel: String, val fullLabel: String) {
    SEN("SEN", "Sen", "Senin"),
    SEL("SEL", "Sel", "Selasa"),
    RAB("RAB", "Rab", "Rabu"),
    KAM("KAM", "Kam", "Kamis"),
    JUM("JUM", "Jum", "Jumat"),
    SAB("SAB", "Sab", "Sabtu"),
    MIN("MIN", "Min", "Minggu");

    companion object {
        fun fromRaw(raw: String?): DayCode? = entries.firstOrNull { it.code == raw }
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val experienceLevel: String = ExperienceLevel.BEGINNER.name,
    val trainingGoal: String = TrainingGoal.STRENGTH.name,
    val customGoal: String? = null,
    val preferredUnit: String = WeightUnit.KG.name,
    val weeklyTargetDays: Long = 3L,
    val bodyWeightKg: Double? = null,
    val heightCm: Double? = null,
    val darkThemeEnabled: Boolean = true,
    val onboardingDone: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val unitEnum: WeightUnit get() = WeightUnit.fromRaw(preferredUnit)
    val goalEnum: TrainingGoal get() = TrainingGoal.fromRaw(trainingGoal)
    val experienceEnum: ExperienceLevel get() = ExperienceLevel.fromRaw(experienceLevel)
}

@Keep
@IgnoreExtraProperties
data class ExerciseDefinition(
    val id: String = "",
    val name: String = "",
    val aliases: List<String> = emptyList(),
    val primaryMuscle: String = MuscleGroup.CHEST.name,
    val secondaryMuscles: List<String> = emptyList(),
    val equipment: String = EquipmentType.BARBELL.name,
    val movementPattern: String = MovementPattern.PUSH.name,
    val description: String = "",
    val customCreated: Boolean = false
) {
    val muscleEnum: MuscleGroup get() = MuscleGroup.fromRaw(primaryMuscle)
    val equipmentEnum: EquipmentType get() = EquipmentType.fromRaw(equipment)
    val patternEnum: MovementPattern get() = MovementPattern.fromRaw(movementPattern)
}

@Keep
@IgnoreExtraProperties
data class CustomExerciseDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val aliases: List<String> = emptyList(),
    val primaryMuscle: String = MuscleGroup.CHEST.name,
    val equipment: String = EquipmentType.DUMBBELL.name,
    val movementPattern: String = MovementPattern.PUSH.name,
    val description: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDefinition(): ExerciseDefinition = ExerciseDefinition(
        id = id,
        name = name,
        aliases = aliases,
        primaryMuscle = primaryMuscle,
        secondaryMuscles = emptyList(),
        equipment = equipment,
        movementPattern = movementPattern,
        description = description,
        customCreated = true
    )
}

@Keep
@IgnoreExtraProperties
data class TemplateExercise(
    val exerciseId: String = "",
    val exerciseName: String = "",
    val muscleGroup: String = MuscleGroup.CHEST.name,
    val equipment: String = EquipmentType.BARBELL.name,
    val targetSets: Long = 3L,
    val targetRepMin: Long = 8L,
    val targetRepMax: Long = 10L,
    val restSeconds: Long = 90L,
    val notes: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "exerciseId" to exerciseId,
        "exerciseName" to exerciseName,
        "muscleGroup" to muscleGroup,
        "equipment" to equipment,
        "targetSets" to targetSets,
        "targetRepMin" to targetRepMin,
        "targetRepMax" to targetRepMax,
        "restSeconds" to restSeconds,
        "notes" to notes
    )
}

@Keep
@IgnoreExtraProperties
data class WorkoutTemplate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val description: String = "",
    val scheduledDays: List<String> = emptyList(),
    val exercises: List<TemplateExercise> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkoutSetLog(
    val setNumber: Long = 1L,
    val weightKg: Double = 0.0,
    val reps: Long = 0L,
    val completed: Boolean = false,
    val note: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "setNumber" to setNumber,
        "weightKg" to weightKg,
        "reps" to reps,
        "completed" to completed,
        "note" to note
    )
}

@Keep
@IgnoreExtraProperties
data class SessionExerciseLog(
    val exerciseId: String = "",
    val exerciseName: String = "",
    val muscleGroup: String = MuscleGroup.CHEST.name,
    val equipment: String = EquipmentType.BARBELL.name,
    val restSeconds: Long = 90L,
    val notes: String = "",
    val sets: List<WorkoutSetLog> = emptyList()
) {
    fun toMap(): Map<String, Any> = mapOf(
        "exerciseId" to exerciseId,
        "exerciseName" to exerciseName,
        "muscleGroup" to muscleGroup,
        "equipment" to equipment,
        "restSeconds" to restSeconds,
        "notes" to notes,
        "sets" to sets.map { it.toMap() }
    )
}

@Keep
@IgnoreExtraProperties
data class WorkoutSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val sourceTemplateId: String = "",
    val status: String = SessionStatus.ACTIVE.name,
    val durationSeconds: Long = 0L,
    val totalVolumeKg: Double = 0.0,
    val completedSetsCount: Long = 0L,
    val notes: String = "",
    val exercises: List<SessionExerciseLog> = emptyList(),
    @ServerTimestamp val startedAt: Timestamp? = null,
    @ServerTimestamp val finishedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: SessionStatus get() = SessionStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class PersonalRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val exerciseId: String = "",
    val exerciseName: String = "",
    val heaviestWeightKg: Double = 0.0,
    val heaviestReps: Long = 1L,
    val mostRepsWeightKg: Double = 0.0,
    val mostRepsCount: Long = 1L,
    val estimatedOneRmKg: Double = 0.0,
    val sessionId: String = "",
    @ServerTimestamp val achievedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object StrengthMath {
    private const val KG_TO_LB = 2.20462262

    fun toDisplayWeight(weightKg: Double, unit: WeightUnit): Double {
        val raw = if (unit == WeightUnit.KG) weightKg else weightKg * KG_TO_LB
        return (raw * 10.0).roundToInt() / 10.0
    }

    fun toStorageKg(displayWeight: Double, unit: WeightUnit): Double {
        val kg = if (unit == WeightUnit.KG) displayWeight else displayWeight / KG_TO_LB
        return (kg * 100.0).roundToInt() / 100.0
    }

    fun formatWeight(weightKg: Double, unit: WeightUnit): String {
        val value = toDisplayWeight(weightKg, unit)
        val formatted = if (value % 1.0 == 0.0) {
            value.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", value)
        }
        return "$formatted ${unit.symbol}"
    }

    fun formatVolume(volumeKg: Double, unit: WeightUnit): String {
        val value = toDisplayWeight(volumeKg, unit)
        return "${value.roundToInt()} ${unit.symbol}"
    }

    /**
     * Epley formula for estimated 1RM. Always labeled explicitly as an estimate in UI.
     */
    fun estimateOneRmKg(weightKg: Double, reps: Long): Double {
        if (weightKg <= 0.0 || reps <= 0L) return 0.0
        if (reps == 1L) return weightKg
        val cappedReps = reps.coerceAtMost(30L)
        val estimate = weightKg * (1.0 + cappedReps / 30.0)
        return (estimate * 10.0).roundToInt() / 10.0
    }

    fun computeTotalVolumeKg(exercises: List<SessionExerciseLog>): Double {
        var total = 0.0
        for (ex in exercises) {
            for (set in ex.sets) {
                if (set.completed && set.reps > 0 && set.weightKg > 0.0) {
                    total += set.weightKg * set.reps
                }
            }
        }
        return (total * 10.0).roundToInt() / 10.0
    }

    fun computeCompletedSetsCount(exercises: List<SessionExerciseLog>): Long {
        var count = 0L
        for (ex in exercises) {
            for (set in ex.sets) {
                if (set.completed) count++
            }
        }
        return count
    }

    fun formatDuration(seconds: Long): String {
        val safe = seconds.coerceAtLeast(0L)
        val hrs = safe / 3600
        val mins = (safe % 3600) / 60
        val secs = safe % 60
        return if (hrs > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }
}

package com.prictice.intelligentrecipe.ui.health

sealed class HealthProfileEvent {
    data class GenderChanged(val value: String) : HealthProfileEvent()
    data class AgeChanged(val value: String) : HealthProfileEvent()
    data class HeightChanged(val value: String) : HealthProfileEvent()
    data class WeightChanged(val value: String) : HealthProfileEvent()
    data class GoalChanged(val value: String) : HealthProfileEvent()
    data class DietPreferenceChanged(val value: String) : HealthProfileEvent()
    data class AllergiesChanged(val value: String) : HealthProfileEvent()
    data class CalorieTargetChanged(val value: String) : HealthProfileEvent()
    data class ProteinTargetChanged(val value: String) : HealthProfileEvent()
    data class FatTargetChanged(val value: String) : HealthProfileEvent()
    data class CarbsTargetChanged(val value: String) : HealthProfileEvent()
    object ClearManualTargetsForAutoCalc : HealthProfileEvent()
    object Save : HealthProfileEvent()
    object DismissMessage : HealthProfileEvent()
}

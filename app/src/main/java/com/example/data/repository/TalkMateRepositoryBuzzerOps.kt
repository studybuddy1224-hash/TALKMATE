package com.example.data.repository

import com.example.data.firebase.BuzzerAlertLogFs
import com.example.data.firebase.CategoryBuzzerRuleFs
import com.example.data.firebase.SymbolBuzzerRuleFs
import com.example.data.firebase.addBuzzerAlertLog
import com.example.data.firebase.upsertCategoryBuzzerRule
import com.example.data.firebase.upsertSymbolBuzzerRule
import com.example.data.local.BuzzerAlertLogEntity
import com.example.data.local.CategoryBuzzerRuleEntity
import com.example.data.local.SymbolBuzzerRuleEntity

suspend fun TalkMateRepository.getSymbolBuzzerRuleOnce(symbolId: String): SymbolBuzzerRuleEntity? =
    daoRef.getSymbolBuzzerRuleOnce(symbolId)

suspend fun TalkMateRepository.getParentSettingsSnapshot(): com.example.data.local.ParentSettingsEntity =
    daoRef.getParentSettingsOnce() ?: com.example.data.local.ParentSettingsEntity()

suspend fun TalkMateRepository.saveSymbolBuzzerRule(rule: SymbolBuzzerRuleEntity) {
    val clean = rule.copy(updatedAt = System.currentTimeMillis())
    daoRef.upsertSymbolBuzzerRule(clean)
    firestoreRef?.upsertSymbolBuzzerRule(
        SymbolBuzzerRuleFs(
            symbolId = clean.symbolId,
            symbolLabel = clean.symbolLabel,
            categoryKey = clean.categoryKey,
            enabled = clean.enabled,
            patternOverride = clean.patternOverride,
            ledOverride = clean.ledOverride,
            buzzerMode = clean.buzzerMode
        )
    )
}

suspend fun TalkMateRepository.saveCategoryBuzzerRule(rule: CategoryBuzzerRuleEntity) {
    val clean = rule.copy(updatedAt = System.currentTimeMillis())
    daoRef.upsertCategoryBuzzerRule(clean)
    firestoreRef?.upsertCategoryBuzzerRule(
        CategoryBuzzerRuleFs(
            categoryKey = clean.categoryKey,
            enabled = clean.enabled
        )
    )
}

suspend fun TalkMateRepository.recordBuzzerAlertLog(log: BuzzerAlertLogEntity): Long {
    val rowId = daoRef.insertBuzzerAlertLog(log)
    firestoreRef?.addBuzzerAlertLog(
        docId = "buzz_${log.createdAt}_$rowId",
        log = BuzzerAlertLogFs(
            symbolId = log.symbolId,
            symbolLabel = log.symbolLabel,
            categoryKey = log.categoryKey,
            deviceName = log.deviceName,
            pattern = log.pattern,
            status = log.status,
            detail = log.detail
        )
    )
    return rowId
}

suspend fun TalkMateRepository.clearBuzzerAlertHistory() {
    daoRef.clearBuzzerAlertLogs()
}

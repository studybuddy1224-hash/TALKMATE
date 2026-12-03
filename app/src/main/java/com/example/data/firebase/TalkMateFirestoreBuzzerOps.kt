package com.example.data.firebase

import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

suspend fun TalkMateFirestoreRepository.upsertSymbolBuzzerRule(rule: SymbolBuzzerRuleFs): Result<Unit> {
    return try {
        val uid = requireUserId()
        val cleanId = sanitizeId(rule.symbolId)
        val ref = userDoc(uid).collection("symbolBuzzerRules").document(cleanId)
        val snap = ref.get().await()
        val cleanBuzzerMode = when (rule.buzzerMode.uppercase()) {
            "ON", "OFF", "AUTO" -> rule.buzzerMode.uppercase()
            else -> "AUTO"
        }
        val common = mapOf(
            "symbolId" to rule.symbolId.take(80).ifBlank { cleanId },
            "symbolLabel" to rule.symbolLabel.take(80).ifBlank { "Symbol" },
            "categoryKey" to rule.categoryKey.take(40).ifBlank { "NEEDS_WANTS" },
            "enabled" to rule.enabled,
            "patternOverride" to rule.patternOverride.take(32),
            "ledOverride" to rule.ledOverride.take(16),
            "buzzerMode" to cleanBuzzerMode,
            "targetDeviceAddress" to rule.targetDeviceAddress.take(32),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (snap.exists()) {
            ref.update(common).await()
        } else {
            val createMap = HashMap(common).apply {
                put("userId", uid)
                put("createdAt", FieldValue.serverTimestamp())
            }
            ref.set(createMap).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.WRITE, "symbolBuzzerRules/${rule.symbolId}"))
    }
}

suspend fun TalkMateFirestoreRepository.upsertCategoryBuzzerRule(rule: CategoryBuzzerRuleFs): Result<Unit> {
    return try {
        val uid = requireUserId()
        val cleanId = sanitizeId(rule.categoryKey)
        val ref = userDoc(uid).collection("categoryBuzzerRules").document(cleanId)
        val snap = ref.get().await()
        val common = mapOf(
            "categoryKey" to rule.categoryKey.take(40).ifBlank { cleanId },
            "enabled" to rule.enabled,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (snap.exists()) {
            ref.update(common).await()
        } else {
            val createMap = HashMap(common).apply {
                put("userId", uid)
                put("createdAt", FieldValue.serverTimestamp())
            }
            ref.set(createMap).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.WRITE, "categoryBuzzerRules/${rule.categoryKey}"))
    }
}

suspend fun TalkMateFirestoreRepository.addBuzzerAlertLog(docId: String, log: BuzzerAlertLogFs): Result<Unit> {
    return try {
        val uid = requireUserId()
        val ref = userDoc(uid).collection("buzzerLogs").document(sanitizeId(docId))
        val payload = mapOf(
            "userId" to uid,
            "symbolId" to log.symbolId.take(80),
            "symbolLabel" to log.symbolLabel.take(80),
            "categoryKey" to log.categoryKey.take(40),
            "deviceName" to log.deviceName.take(80),
            "pattern" to log.pattern.take(32),
            "status" to log.status.take(32),
            "detail" to log.detail.take(240),
            "createdAt" to FieldValue.serverTimestamp()
        )
        ref.set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.CREATE, "buzzerLogs/$docId"))
    }
}

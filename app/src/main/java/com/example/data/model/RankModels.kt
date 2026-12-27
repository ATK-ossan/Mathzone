package com.example.data.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.TierBronze
import com.example.ui.theme.TierChallenger
import com.example.ui.theme.TierDiamond
import com.example.ui.theme.TierGold
import com.example.ui.theme.TierMaster
import com.example.ui.theme.TierPlatinum
import com.example.ui.theme.TierSilver
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class RankTier(
    val displayNameVi: String,
    val taglineVi: String,
    val minLp: Int,
    val maxLpExclusive: Int,
    val accentColor: Color,
    val shortCode: String,
) {
    BRONZE(
        displayNameVi = "Bấm Nhầm Rad",
        taglineVi = "Máy tính để chế độ Radian quanh năm",
        minLp = 0,
        maxLpExclusive = 300,
        accentColor = TierBronze,
        shortCode = "RAD",
    ),
    SILVER(
        displayNameVi = "Khoanh Bừa Có Hệ",
        taglineVi = "Phân vân C hay D, chốt ngay câu A",
        minLp = 300,
        maxLpExclusive = 600,
        accentColor = TierSilver,
        shortCode = "KB",
    ),
    GOLD(
        displayNameVi = "Quên Dấu Trừ",
        taglineVi = "Giải đúng cả trang, sai mỗi dấu âm",
        minLp = 600,
        maxLpExclusive = 1000,
        accentColor = TierGold,
        shortCode = "−+",
    ),
    PLATINUM(
        displayNameVi = "Đạo Hàm Thần Chưởng",
        taglineVi = "Gặp câu khó là lấy đạo hàm cho yên tâm",
        minLp = 1000,
        maxLpExclusive = 1500,
        accentColor = TierPlatinum,
        shortCode = "f'",
    ),
    DIAMOND(
        displayNameVi = "Chiến Thần Casio",
        taglineVi = "Bấm 580VNX nhanh hơn chớp mắt",
        minLp = 1500,
        maxLpExclusive = 2100,
        accentColor = TierDiamond,
        shortCode = "FX",
    ),
    MASTER(
        displayNameVi = "Thợ Săn 9+",
        taglineVi = "Vận dụng cao nhìn đề phát ra ngay",
        minLp = 2100,
        maxLpExclusive = 2800,
        accentColor = TierMaster,
        shortCode = "9+",
    ),
    CHALLENGER(
        displayNameVi = "Trùm Cuối Gauss",
        taglineVi = "Đề thi THPT cũng phải nể vài phần",
        minLp = 2800,
        maxLpExclusive = 99999,
        accentColor = TierChallenger,
        shortCode = "G*",
    );

    companion object {
        fun fromLp(lp: Int): RankTier = when {
            lp >= CHALLENGER.minLp -> CHALLENGER
            lp >= MASTER.minLp -> MASTER
            lp >= DIAMOND.minLp -> DIAMOND
            lp >= PLATINUM.minLp -> PLATINUM
            lp >= GOLD.minLp -> GOLD
            lp >= SILVER.minLp -> SILVER
            else -> BRONZE
        }

        fun fromRaw(raw: String?): RankTier =
            entries.firstOrNull { it.name == raw } ?: BRONZE

        fun progressInTier(lp: Int): Float {
            val tier = fromLp(lp)
            if (tier == CHALLENGER) return 1f
            val span = (tier.maxLpExclusive - tier.minLp).coerceAtLeast(1)
            return ((lp - tier.minLp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }

        fun lpToNextTier(lp: Int): Int {
            val tier = fromLp(lp)
            return if (tier == CHALLENGER) 0 else (tier.maxLpExclusive - lp).coerceAtLeast(0)
        }

        fun nextTier(tier: RankTier): RankTier? {
            val idx = entries.indexOf(tier)
            return if (idx in 0 until entries.lastIndex) entries[idx + 1] else null
        }

        fun recommendedDifficulty(lp: Int): Int = when {
            lp >= DIAMOND.minLp -> 3
            lp >= GOLD.minLp -> 2
            else -> 1
        }
    }
}

enum class MathTopic(
    val id: String,
    val titleVi: String,
    val shortTitle: String,
    val symbol: String,
    val gradesLabel: String,
) {
    ALL("ALL", "Tổng hợp THPT", "Tổng hợp", "Σ", "Lớp 10–12"),
    HAM_SO("HAM_SO", "Hàm số & Đạo hàm", "Hàm số", "f'(x)", "Lớp 11–12"),
    LOG_MU("LOG_MU", "Mũ & Logarit", "Mũ & Log", "log₂", "Lớp 11–12"),
    TICH_PHAN("TICH_PHAN", "Nguyên hàm & Tích phân", "Tích phân", "∫", "Lớp 12"),
    LUONG_GIAC("LUONG_GIAC", "Lượng giác", "Lượng giác", "sin", "Lớp 10–11"),
    TO_HOP("TO_HOP", "Tổ hợp & Xác suất", "Xác suất", "Cₙᵏ", "Lớp 10–12"),
    HINH_KG("HINH_KG", "Hình học không gian", "Hình KG", "V", "Lớp 11–12"),
    OXYZ("OXYZ", "Tọa độ Oxy & Oxyz", "Tọa độ", "u⃗", "Lớp 10 & 12"),
    DAY_SO("DAY_SO", "Dãy số & Giới hạn", "Dãy số", "lim", "Lớp 11");

    companion object {
        val playableTopics: List<MathTopic> = entries.filter { it != ALL }
        fun fromId(raw: String?): MathTopic =
            entries.firstOrNull { it.id == raw } ?: ALL
    }
}

enum class GameMode(
    val id: String,
    val titleVi: String,
    val questionCount: Int,
    val secondsPerQuestion: Int,
    val maxLives: Int,
) {
    RANKED("RANKED", "Leo Rank", 8, 45, 3),
    SPEED("SPEED", "Tốc Chiến", 6, 20, 2),
    TOPIC("TOPIC", "Luyện Đề", 6, 55, 6);

    companion object {
        fun fromId(raw: String?): GameMode =
            entries.firstOrNull { it.id == raw } ?: RANKED
    }
}

enum class MathAvatar(val key: String, val symbol: String, val labelVi: String) {
    SIGMA("sigma", "Σ", "Tổng Sigma"),
    PI("pi", "π", "Hằng số Pi"),
    INTEGRAL("integral", "∫", "Tích phân"),
    DELTA("delta", "Δ", "Biệt thức Delta"),
    OMEGA("omega", "Ω", "Không gian mẫu"),
    INFINITY("infinity", "∞", "Vô cực");

    companion object {
        fun fromKey(raw: String?): MathAvatar =
            entries.firstOrNull { it.key == raw } ?: SIGMA
    }
}

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Thí sinh THPT",
    val gradeLevel: Long = 12L,
    val avatarKey: String = "sigma",
    val lp: Long = 0L,
    val peakLp: Long = 0L,
    val tier: String = RankTier.BRONZE.name,
    val wins: Long = 0L,
    val losses: Long = 0L,
    val totalAnswered: Long = 0L,
    val totalCorrect: Long = 0L,
    val currentStreak: Long = 0L,
    val bestStreak: Long = 0L,
    val showOnBoard: Boolean = true,
    val lastTopic: String = MathTopic.ALL.id,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val rankTier: RankTier get() = RankTier.fromLp(lp.toInt())
    val avatar: MathAvatar get() = MathAvatar.fromKey(avatarKey)
    val totalMatches: Long get() = wins + losses
    val winRatePercent: Int
        get() = if (totalMatches == 0L) 0 else ((wins.toDouble() / totalMatches.toDouble()) * 100.0).toInt()
    val accuracyPercent: Int
        get() = if (totalAnswered == 0L) 0 else ((totalCorrect.toDouble() / totalAnswered.toDouble()) * 100.0).toInt()
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val gradeLevel: Long = 12L,
    val avatarKey: String = "sigma",
    val lp: Long = 0L,
    val tier: String = RankTier.BRONZE.name,
    val wins: Long = 0L,
    val bestStreak: Long = 0L,
    val showOnBoard: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val rankTier: RankTier get() = RankTier.fromLp(lp.toInt())
    val avatar: MathAvatar get() = MathAvatar.fromKey(avatarKey)
}

@Keep
@IgnoreExtraProperties
data class MatchRecord(
    @DocumentId val id: String = "",
    val mode: String = GameMode.RANKED.id,
    val topic: String = MathTopic.ALL.id,
    val gradeFilter: Long = 0L,
    val totalQuestions: Long = 0L,
    val correctCount: Long = 0L,
    val bestCombo: Long = 0L,
    val lpDelta: Long = 0L,
    val lpAfter: Long = 0L,
    val durationSeconds: Long = 1L,
    val victory: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    val gameMode: GameMode get() = GameMode.fromId(mode)
    val mathTopic: MathTopic get() = MathTopic.fromId(topic)
}

data class MathQuestion(
    val id: String,
    val topic: MathTopic,
    val grade: Int,
    val difficulty: Int, // 1 = Cơ bản, 2 = Vận dụng, 3 = Vận dụng cao
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val solution: String,
)

data class MatchResultSummary(
    val mode: GameMode,
    val topic: MathTopic,
    val gradeFilter: Int,
    val totalQuestions: Int,
    val correctCount: Int,
    val bestCombo: Int,
    val lpBefore: Int,
    val lpDelta: Int,
    val lpAfter: Int,
    val tierBefore: RankTier,
    val tierAfter: RankTier,
    val durationSeconds: Int,
    val victory: Boolean,
    val promoted: Boolean,
    val savedRemotely: Boolean,
    val saveError: String? = null,
)

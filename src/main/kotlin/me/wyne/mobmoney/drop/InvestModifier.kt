package me.wyne.mobmoney.drop

import com.google.inject.Singleton
import org.bigcraft.invest.api.InvestApi

interface InvestModifier {
    fun multiplier(routeKey: String, default: Double = 1.0): Double
}

@Singleton
class LocalInvestModifier : InvestModifier {
    override fun multiplier(routeKey: String, default: Double): Double = default
}

@Singleton
class LiveInvestModifier : InvestModifier {
    override fun multiplier(routeKey: String, default: Double): Double =
        if (routeKey.isBlank()) default else InvestApi.getProvider()?.getModifier(routeKey, default) ?: default
}

package me.wyne.mobmoney.module

import com.google.inject.AbstractModule
import me.wyne.mobmoney.MobMoney
import me.wyne.mobmoney.drop.InvestModifier
import me.wyne.mobmoney.drop.LocalInvestModifier

object InvestModule : AbstractModule() {
    override fun configure() {
        if (isInvestPresent()) {
            install(InvestApiModule)
            return
        }
        MobMoney.logger.warn("Invest not found, mob experience investment modifier is ignored")
        bind(InvestModifier::class.java).to(LocalInvestModifier::class.java)
    }

    private fun isInvestPresent() = try {
        Class.forName("org.bigcraft.invest.api.InvestApi")
        true
    } catch (_: ClassNotFoundException) {
        false
    }
}

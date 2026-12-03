package me.wyne.mobmoney.module

import com.google.inject.AbstractModule
import me.wyne.mobmoney.drop.InvestModifier
import me.wyne.mobmoney.drop.LiveInvestModifier

internal object InvestApiModule : AbstractModule() {
    override fun configure() {
        bind(InvestModifier::class.java).to(LiveInvestModifier::class.java)
    }
}

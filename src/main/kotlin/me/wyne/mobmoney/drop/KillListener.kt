package me.wyne.mobmoney.drop

import com.google.inject.Inject
import com.google.inject.Singleton
import me.wyne.wutils.config.Config
import me.wyne.wutils.config.ConfigEntry
import me.wyne.wutils.i18n.I18n
import me.wyne.wutils.i18n.kotlin.placeholderComponent
import me.wyne.wutils.i18n.kotlin.replaceComponent
import net.kyori.adventure.text.Component
import me.wyne.mobmoney.MobMoney
import me.wyne.mobmoney.api.MoneyDropEvent
import me.wyne.mobmoney.config.CurrencyConfig
import me.wyne.mobmoney.config.MessageConfig
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDeathEvent

@Singleton
class KillListener @Inject constructor(
    plugin: MobMoney,
    private val dropProvider: DropProvider,
    private val multiplierProvider: MultiplierProvider,
    private val xpMultiplierProvider: XpMultiplierProvider,
    private val invest: InvestModifier,
    private val currencyConfig: CurrencyConfig,
    private val messageConfig: MessageConfig,
) : Listener {

    @ConfigEntry(section = "invest", comment = "Invest route key multiplying mob experience drops; leave empty to disable")
    private val expRoute = "exp"

    init {
        Config.global.registerConfigObject(this)
        Bukkit.getPluginManager().registerEvents(this, plugin)
    }

    @EventHandler
    fun onEntityDeath(e: EntityDeathEvent) {
        if (e.entity is Player) return
        val player = e.entity.killer ?: return
        val entityType = e.entityType
        val baseDrop = dropProvider.getDrop(entityType)
        val multiplier = multiplierProvider.getMultiplier(player)
        val xpMultiplier = xpMultiplierProvider.getMultiplier(player) * invest.multiplier(expRoute)
        e.droppedExp = (e.droppedExp * xpMultiplier).toInt()
        val event = MoneyDropEvent(player, baseDrop, multiplier)
        if (!event.callEvent())
            return
        val drop = event.baseDrop * event.multiplier
        currencyConfig.currency.async().add(player.uniqueId, drop)

        val entityName: Component =
            if (I18n.global!!.accessor(player, entityType.name).contains()) player.placeholderComponent(entityType.name).get()
            else Component.text(e.entity.name)

        if (messageConfig.showChatMessage) {
            player.placeholderComponent("info-drop-chat", currencyConfig.getReplacements(drop))
                .replace("entity" replaceComponent entityName).sendMessage(player)
        }

        if (messageConfig.showActionBarMessage) {
            player.placeholderComponent("info-drop-action-bar", currencyConfig.getReplacements(drop))
                .replace("entity" replaceComponent entityName).sendActionBar(player)
        }
    }

}

package me.wyne.mobmoney.drop

import com.google.inject.Singleton
import me.wyne.wutils.common.kotlin.config.getDoubleRange
import me.wyne.wutils.common.kotlin.range.DoubleRange
import me.wyne.wutils.common.kotlin.range.randomOrNull
import me.wyne.wutils.common.loadable.LoadableMeta
import me.wyne.wutils.config.configurables.attribute.GenericFactory
import me.wyne.mobmoney.LoadableProvider
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.entity.Ambient
import org.bukkit.entity.Animals
import org.bukkit.entity.EnderDragon
import org.bukkit.entity.EntityType
import org.bukkit.entity.Ghast
import org.bukkit.entity.IronGolem
import org.bukkit.entity.Monster
import org.bukkit.entity.Phantom
import org.bukkit.entity.Shulker
import org.bukkit.entity.Slime
import org.bukkit.entity.Snowman
import org.bukkit.entity.WaterMob
import java.util.EnumMap
import java.util.EnumSet

@Singleton
@LoadableMeta(priority = 0)
class DropProvider : LoadableProvider<DoubleRange>("drop", Factory) {

    private val entityToDrop = EnumMap<EntityType, DoubleRange>(EntityType::class.java)

    override fun load(config: ConfigurationSection) {
        super.load(config)
        entityToDrop.clear()
        loadedMap.forEach { (key, range) ->
            val entityType = runCatching { EntityType.valueOf(key) }.getOrNull()
            if (entityType != null) {
                entityToDrop[entityType] = range
                return@forEach
            }
            CATEGORY_MAP[key]?.forEach { type -> entityToDrop.putIfAbsent(type, range) }
        }
    }

    fun getDrop(entityType: EntityType): Double =
        entityToDrop[entityType]?.randomOrNull() ?: 0.0

    object Factory : GenericFactory<DoubleRange> {
        override fun create(key: String, config: ConfigurationSection): DoubleRange =
            config.getDoubleRange(key)
    }

    companion object EntityCategories {
        private fun entitiesOf(vararg categories: Class<*>): Set<EntityType> =
            EntityType.entries
                .filter { type -> type.entityClass?.let { entity -> categories.any { it.isAssignableFrom(entity) } } == true }
                .toSet()

        val CATEGORY_MAP: Map<String, Set<EntityType>> = mapOf(
            "ANY" to EnumSet.allOf(EntityType::class.java),
            "MONSTERS" to entitiesOf(
                Monster::class.java,
                Ghast::class.java,
                Phantom::class.java,
                Slime::class.java,
                Shulker::class.java,
                EnderDragon::class.java
            ),
            "ANIMALS" to entitiesOf(
                Animals::class.java,
                Ambient::class.java,
                WaterMob::class.java,
                IronGolem::class.java,
                Snowman::class.java
            )
        )
    }

}

package kr.cobbleverse.realrandom

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.server.MinecraftServer
import net.minecraft.world.level.storage.LevelResource
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID

/** config/cobbleverse_real_random_starter.json */
data class RandomStarterConfig(
    var tabName: String = "진짜진짜 랜덤",
    var count: Int = 3,
    var level: Int = 5,
    var heldItem: String = "cobblemon:oran_berry",   // 빈 문자열이면 지급 안 함
    var excludeSpecies: List<String> = emptyList(),  // 예: ["mewtwo", "arceus"]
    var excludeLabels: List<String> = emptyList()    // 예: ["legendary", "mythical", "ultra_beast", "paradox"]
)

object RandomStarterStore {
    const val CATEGORY_NAME = "RealRandom"

    private val gson = GsonBuilder().setPrettyPrinting().create()
    private val random = java.util.Random()

    var config = RandomStarterConfig()
        private set

    private var dataPath: Path? = null
    private var data: MutableMap<String, List<String>> = mutableMapOf()

    @Synchronized
    fun load(server: MinecraftServer) {
        // 설정
        val cfgPath = FabricLoader.getInstance().configDir.resolve("cobbleverse_real_random_starter.json")
        config = try {
            if (Files.exists(cfgPath)) {
                gson.fromJson(Files.readString(cfgPath), RandomStarterConfig::class.java) ?: RandomStarterConfig()
            } else RandomStarterConfig()
        } catch (e: Exception) {
            RealRandomStarter.LOGGER.error("설정 파일을 읽지 못해 기본값을 사용합니다", e)
            RandomStarterConfig()
        }
        Files.createDirectories(cfgPath.parent)
        Files.writeString(cfgPath, gson.toJson(config))

        // 플레이어별 저장 데이터 (월드 폴더 안)
        val path = server.getWorldPath(LevelResource.ROOT).resolve("data").resolve("cobbleverse_real_random_starter.json")
        dataPath = path
        data = try {
            if (Files.exists(path)) {
                val type = object : TypeToken<MutableMap<String, List<String>>>() {}.type
                gson.fromJson<MutableMap<String, List<String>>>(Files.readString(path), type) ?: mutableMapOf()
            } else mutableMapOf()
        } catch (e: Exception) {
            RealRandomStarter.LOGGER.error("저장 데이터를 읽지 못했습니다", e)
            mutableMapOf()
        }
    }

    @Synchronized
    fun save() {
        val path = dataPath ?: return
        Files.createDirectories(path.parent)
        Files.writeString(path, gson.toJson(data))
    }

    /** 이 플레이어의 고정된 랜덤 스타팅(종 이름 목록). 없으면 새로 뽑아서 저장. */
    @Synchronized
    fun getOrCreate(player: UUID): List<String> {
        val key = player.toString()
        data[key]?.let { if (it.isNotEmpty()) return it }

        val pool = buildPool()
        if (pool.isEmpty()) return emptyList()
        val picks = pool.shuffled(random).take(config.count.coerceAtLeast(1))
        data[key] = picks
        save()
        return picks
    }

    /** Cobblemon PokemonProperties 문자열. 기본 스타팅(starters.json)과 같은 형식. */
    fun toPropertyString(speciesId: String): String {
        val sb = StringBuilder(speciesId).append(" level=").append(config.level)
        if (config.heldItem.isNotBlank()) sb.append(" held_item=").append(config.heldItem)
        return sb.toString()
    }

    private fun buildPool(): List<String> {
        val excludedSpecies = config.excludeSpecies.map { it.lowercase() }.toSet()
        val excludedLabels = config.excludeLabels.map { it.lowercase() }.toSet()
        return PokemonSpecies.implemented
            .filter { sp ->
                val id = sp.resourceIdentifier
                id.path !in excludedSpecies &&
                    sp.labels.none { it.lowercase() in excludedLabels }
            }
            .map { sp ->
                val id = sp.resourceIdentifier
                if (id.namespace == "cobblemon") id.path else id.toString()
            }
            .distinct()
    }
}

package kr.cobbleverse.realrandom

import com.cobblemon.mod.common.api.pokemon.PokemonProperties
import com.cobblemon.mod.common.api.starter.StarterCategory
import com.cobblemon.mod.common.starter.CobblemonStarterHandler
import net.minecraft.server.level.ServerPlayer

/**
 * 기본 스타팅 탭들 뒤에 '진짜진짜 랜덤' 탭을 붙인다.
 * 탭의 3마리는 플레이어별로 처음 한 번만 뽑아 파일에 저장하므로
 * 탭을 닫았다 다시 열어도, 서버를 재시작해도 바뀌지 않는다.
 */
class RandomStarterHandler : CobblemonStarterHandler() {

    override fun getStarterList(player: ServerPlayer): List<StarterCategory> {
        val base = super.getStarterList(player)
        val picks = try {
            RandomStarterStore.getOrCreate(player.uuid)
        } catch (e: Exception) {
            RealRandomStarter.LOGGER.error("랜덤 스타팅 생성 실패", e)
            return base
        }
        if (picks.isEmpty()) return base

        val cfg = RandomStarterStore.config
        val pokemon = picks.map { PokemonProperties.parse(RandomStarterStore.toPropertyString(it)) }
        val category = StarterCategory(RandomStarterStore.CATEGORY_NAME, cfg.tabName, pokemon)
        return base.filter { it.name != RandomStarterStore.CATEGORY_NAME } + category
    }
}

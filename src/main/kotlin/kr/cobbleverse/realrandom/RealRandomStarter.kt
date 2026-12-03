package kr.cobbleverse.realrandom

import com.cobblemon.mod.common.Cobblemon
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import org.slf4j.LoggerFactory

object RealRandomStarter : ModInitializer {
    val LOGGER = LoggerFactory.getLogger("RealRandomStarter")

    override fun onInitialize() {
        ServerLifecycleEvents.SERVER_STARTING.register { server ->
            RandomStarterStore.load(server)
            // Cobblemon 기본 스타터 핸들러를 '랜덤 탭이 추가된' 핸들러로 교체
            Cobblemon.starterHandler = RandomStarterHandler()
            LOGGER.info("진짜진짜 랜덤 스타팅 탭이 등록되었습니다.")
        }
        ServerLifecycleEvents.SERVER_STOPPING.register { RandomStarterStore.save() }
    }
}

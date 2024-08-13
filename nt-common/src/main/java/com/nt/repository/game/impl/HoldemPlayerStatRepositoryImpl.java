package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.RedisLockTypeEnum;
import com.nt.common.lock.AutoReleaseLock;
import com.nt.common.lock.RedisLock;
import com.nt.repository.game.HoldemPlayerStatRepository;
import com.nt.repository.game.domain.holdem.HoldemPlayerStatDO;
import com.nt.repository.game.mapper.HoldemPlayerStatMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
@Slf4j
public class HoldemPlayerStatRepositoryImpl extends ServiceImpl<HoldemPlayerStatMapper, HoldemPlayerStatDO> implements HoldemPlayerStatRepository {

    @Resource
    private RedisLock redisLock;

    @Override
    public List<HoldemPlayerStatDO> listByUserId(Long userId, Integer walletType, LocalDate minStatDay) {
        LambdaUpdateWrapper<HoldemPlayerStatDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(HoldemPlayerStatDO::getUserId, userId);
        if (null != walletType) {
            wrapper.eq(HoldemPlayerStatDO::getWalletType, walletType);
        }
        if (null != minStatDay) {
            wrapper.ge(HoldemPlayerStatDO::getStatDay, minStatDay);
        }
        return list(wrapper);
    }

    @Override
    public void saveGameCountStat(Long adminUserId, Long tableId, Long playerId, Long userId, Integer walletType, Integer addGameCount, Integer addWin) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.STAT_SAVE, userId, 8, 10)) {
            if (!lock.getSuccess()) {
                log.warn("holdem stat -> lock fail, userId={}", userId);
            }
            HoldemPlayerStatDO statDO = this.getByPlayer(adminUserId, tableId, playerId, userId, walletType);
            HoldemPlayerStatDO update = new HoldemPlayerStatDO();
            update.setId(statDO.getId());
            update.setTotalGameNum(statDO.getTotalGameNum() + addGameCount);
            update.setWinGameNum(statDO.getWinGameNum() + addWin);
            this.updateById(update);
            log.info("Game Stat -> GameCount: playerId={}, tableId={}, gameCount={}, winnerCount={}",
                    playerId, tableId, addGameCount, addWin);
        } catch (Throwable t) {
            log.error("holdem stat -> error", t);
        }
    }

    @Override
    public void saveBuyInOutStat(Long adminUserId, Long tableId, Long playerId, Long userId, Integer walletType, BigDecimal addBuyIn, BigDecimal addBuyOut) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.STAT_SAVE, userId, 8, 10)) {
            if (!lock.getSuccess()) {
                log.warn("holdem stat -> lock fail, userId={}", userId);
            }
            HoldemPlayerStatDO statDO = this.getByPlayer(adminUserId, tableId, playerId, userId, walletType);
            HoldemPlayerStatDO update = new HoldemPlayerStatDO();
            update.setId(statDO.getId());
            update.setBuyInAmount(statDO.getBuyInAmount().add(addBuyIn));
            update.setBuyOutAmount(statDO.getBuyOutAmount().add(addBuyOut));
            this.updateById(update);
            log.info("Game Stat -> BuyInOut: playerId={}, tableId={}, buyIn={}, buyOut={}",
                    playerId, tableId, addBuyIn, addBuyOut);
        } catch (Throwable t) {
            log.error("holdem stat -> error", t);
        }
    }

    @Override
    public void saveGameActStat(Long adminUserId, Long tableId, Long playerId, Long userId, Integer walletType, Integer addSmallBind, Integer addBigBind,
                                Integer allInNum, Integer raiseNum) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.STAT_SAVE, userId, 8, 10)) {
            if (!lock.getSuccess()) {
                log.warn("holdem stat -> lock fail, userId={}", userId);
            }
            HoldemPlayerStatDO statDO = this.getByPlayer(adminUserId, tableId, playerId, userId, walletType);
            HoldemPlayerStatDO update = new HoldemPlayerStatDO();
            update.setId(statDO.getId());
            update.setSmallBlandTimes(statDO.getSmallBlandTimes() + addSmallBind);
            update.setBigBlandTimes(statDO.getBigBlandTimes() + addBigBind);
            update.setAllInNum(statDO.getAllInNum() + allInNum);
            update.setRaiseNum(statDO.getRaiseNum() + raiseNum);
            this.updateById(update);
            log.info("Game Stat -> GameAct: playerId={}, tableId={}, allIn={}, raise={}, smallBind={}, bigBind={}",
                    playerId, tableId, allInNum, raiseNum, addSmallBind, addBigBind);
        } catch (Throwable t) {
            log.error("holdem stat -> error", t);
        }
    }

    @Override
    public HoldemPlayerStatDO getByPlayer(Long adminUserId, Long tableId, Long playerId, Long userId, Integer walletType) {
        LocalDate now = LocalDate.now();
        LambdaUpdateWrapper<HoldemPlayerStatDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(HoldemPlayerStatDO::getTableId, tableId);
        wrapper.eq(HoldemPlayerStatDO::getPlayerId, playerId);
        wrapper.eq(HoldemPlayerStatDO::getUserId, userId);
        wrapper.eq(HoldemPlayerStatDO::getStatDay, now);
        wrapper.eq(HoldemPlayerStatDO::getWalletType, walletType);
        HoldemPlayerStatDO statDO = getOne(wrapper);
        if (null == statDO) {
            statDO = new HoldemPlayerStatDO();
            statDO.setAdminUserId(adminUserId);
            statDO.setPlayerId(playerId);
            statDO.setTableId(tableId);
            statDO.setUserId(userId);
            statDO.setWalletType(walletType);
            statDO.setTotalGameNum(0);
            statDO.setWinGameNum(0);
            statDO.setAllInNum(0);
            statDO.setRaiseNum(0);
            statDO.setBuyInAmount(BigDecimal.ZERO);
            statDO.setBuyOutAmount(BigDecimal.ZERO);
            statDO.setSmallBlandTimes(0);
            statDO.setBigBlandTimes(0);
            statDO.setStatDay(now);
            this.save(statDO);
        }
        return statDO;
    }
}

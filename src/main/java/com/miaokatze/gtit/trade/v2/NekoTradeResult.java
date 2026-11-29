// SPDX-License-Identifier: AGPL-3.0-only
// Additional terms: see AGPL-ADDITIONAL-TERMS.md in the project root.

package com.miaokatze.gtit.trade.v2;

import com.miaokatze.gtit.util.UiLang;

/**
 * 交易执行结果
 * <p>
 * 封装交易执行后的状态和可选的附加消息。
 * 通过工厂方法创建实例，避免外部直接构造。
 */
public class NekoTradeResult {

    /**
     * 交易结果状态枚举
     */
    public enum Status {
        /** 交易成功 */
        SUCCESS,
        /** 交易组未找到 */
        TRADE_GROUP_NOT_FOUND,
        /** 交易索引越界 */
        TRADE_INDEX_OUT_OF_BOUNDS,
        /** 冷却中 */
        ON_COOLDOWN,
        /** 已达最大交易次数 */
        MAX_TRADES_REACHED,
        /** 前置条件未满足 */
        CONDITION_NOT_SATISFIED,
        /** 猫猫币不足 */
        INSUFFICIENT_CURRENCY,
        /** 输入物品不足 */
        INSUFFICIENT_ITEMS,
        /** 输出槽已满 */
        OUTPUT_FULL,
        /** 机器未成型 */
        NOT_FORMED,
        /** 冷却 -1 的一次性兑换已成功领取 */
        ONE_TIME_REDEEMED
    }

    private final Status status;
    private final String message;

    private NekoTradeResult(Status status, String message) {
        this.status = status;
        this.message = message != null && message.length() > 1024
            ? UiLang.tr("gtit.ui.status_codec.see_the_trade_requirements", message.substring(0, 1000))
            : message;
    }

    /**
     * 创建成功结果
     *
     * @return 成功结果实例
     */
    public static NekoTradeResult success() {
        return new NekoTradeResult(Status.SUCCESS, null);
    }

    /**
     * 创建失败结果（无附加消息）
     *
     * @param status 失败状态
     * @return 失败结果实例
     */
    public static NekoTradeResult fail(Status status) {
        return new NekoTradeResult(status, null);
    }

    /**
     * 创建失败结果（带附加消息）
     *
     * @param status  失败状态
     * @param message 附加消息
     * @return 失败结果实例
     */
    public static NekoTradeResult fail(Status status, String message) {
        return new NekoTradeResult(status, message);
    }

    /**
     * 是否交易成功
     *
     * @return 成功返回 true
     */
    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }

    public Status getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    /** Shared server-side explanation for the status snapshot and the actual click result. */
    public String getDisplayMessage() {
        if (message != null && !message.isEmpty()) return message;
        switch (status) {
            case SUCCESS:
                return UiLang.tr("gtit.ui.trade_result.trade_successful");
            case TRADE_GROUP_NOT_FOUND:
                return UiLang.tr("gtit.ui.trade_result.trade_group_not_found");
            case TRADE_INDEX_OUT_OF_BOUNDS:
                return UiLang.tr("gtit.ui.trade_result.trade_index_out_of_range");
            case ON_COOLDOWN:
                return UiLang.tr("gtit.ui.trade_result.on_cooldown_try_again_later");
            case ONE_TIME_REDEEMED:
                return UiLang.tr("gtit.ui.trade_executor.already_redeemed_one_time_only");
            case MAX_TRADES_REACHED:
                return UiLang.tr("gtit.ui.trade_result.trade_limit_reached");
            case CONDITION_NOT_SATISFIED:
                return UiLang.tr("gtit.ui.trade_result.requirements_not_met");
            case INSUFFICIENT_CURRENCY:
                return UiLang.tr("gtit.ui.trade_result.not_enough_neko_coins");
            case INSUFFICIENT_ITEMS:
                return UiLang.tr("gtit.ui.trade_result.not_enough_input_items");
            case OUTPUT_FULL:
                return UiLang.tr("gtit.ui.trade_result.output_bus_is_full");
            case NOT_FORMED:
                return UiLang.tr("gtit.ui.trade_result.machine_not_formed");
            default:
                return UiLang.tr("gtit.ui.trade_result.trade_failed");
        }
    }
}

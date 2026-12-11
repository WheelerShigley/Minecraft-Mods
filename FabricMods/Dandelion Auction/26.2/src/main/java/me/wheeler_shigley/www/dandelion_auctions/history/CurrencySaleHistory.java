package me.wheeler_shigley.www.dandelion_auctions.history;

import com.google.common.primitives.UnsignedInteger;

import java.math.BigInteger;

public class CurrencySaleHistory {
    private BigInteger netProfit;
    private UnsignedInteger salesCount;

    public CurrencySaleHistory(BigInteger netProfit, UnsignedInteger salesCount) {
        this.netProfit = netProfit;
        this.salesCount = salesCount;
    }
    public CurrencySaleHistory(BigInteger netProfit) {
        this.netProfit = netProfit;
        this.salesCount = UnsignedInteger.ZERO;
    }
    public CurrencySaleHistory() {
        this.netProfit = BigInteger.ZERO;
        this.salesCount = UnsignedInteger.ZERO;
    }

    public void addSale(BigInteger netProfit) {
        this.netProfit = this.netProfit.add(netProfit);
        this.salesCount = this.salesCount.plus(UnsignedInteger.ONE);
    }

    public BigInteger getNetProfit() {
        return netProfit;
    }
    public UnsignedInteger getSalesCount() {
        return salesCount;
    }
}

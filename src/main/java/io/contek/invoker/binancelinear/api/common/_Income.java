package io.contek.invoker.binancelinear.api.common;

import javax.annotation.concurrent.NotThreadSafe;

@NotThreadSafe
public class _Income {

  public String symbol; // trade symbol, if existing
  public String incomeType; // income type
  public Double income; // income amount, signed
  public String asset; // income asset
  public String info; // extra information
  public Long time; // time in millis
  public Long tranId; // transaction id
  public String tradeId; // trade id, if existing
}

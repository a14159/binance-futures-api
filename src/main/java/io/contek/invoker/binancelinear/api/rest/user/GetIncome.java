package io.contek.invoker.binancelinear.api.rest.user;

import io.contek.invoker.binancelinear.api.common._Income;
import io.contek.invoker.binancelinear.api.rest.user.GetIncome.Response;
import io.contek.invoker.commons.actor.IActor;
import io.contek.invoker.commons.rest.RestContext;
import io.contek.invoker.commons.rest.RestMethod;
import io.contek.invoker.commons.rest.RestParams;

import javax.annotation.Nullable;
import javax.annotation.concurrent.NotThreadSafe;
import java.util.ArrayList;

import static io.contek.invoker.commons.rest.RestMethod.GET;

/**
 * Signed {@code GET /fapi/v1/income}.
 *
 * <p>Returns account income history (IP weight 30). Binance retains only the last three months of
 * income history. When {@code startTime} and {@code endTime} are omitted the recent 7-day data is
 * returned; {@code startTime}/{@code endTime} are inclusive. Pagination is controlled by {@code
 * page}; {@code limit} defaults to 100 and must not exceed 1000. The public documentation does not
 * state a guaranteed sort order, so callers should page using {@code page} together with explicit
 * {@code startTime}/{@code endTime} windows.
 *
 * <p>For downstream reconciliation of funding payments, set {@code incomeType} to {@code
 * FUNDING_FEE}. Within a given user and income type, {@code tranId} is unique; it may repeat across
 * different income types. {@code tradeId} is a string and is only present when applicable.
 */
@NotThreadSafe
public final class GetIncome extends UserRestRequest<Response> {

  public static final int DEFAULT_LIMIT = 100;
  public static final int MAX_LIMIT = 1000;

  private String symbol;
  private String incomeType;
  private Long startTime;
  private Long endTime;
  private Integer page;
  private Integer limit;
  private Long recvWindow;

  GetIncome(IActor actor, RestContext context) {
    super(actor, context);
  }

  public GetIncome setSymbol(@Nullable String symbol) {
    this.symbol = symbol;
    return this;
  }

  public GetIncome setIncomeType(@Nullable String incomeType) {
    this.incomeType = incomeType;
    return this;
  }

  public GetIncome setStartTime(@Nullable Long startTime) {
    this.startTime = startTime;
    return this;
  }

  public GetIncome setEndTime(@Nullable Long endTime) {
    this.endTime = endTime;
    return this;
  }

  public GetIncome setPage(@Nullable Integer page) {
    this.page = page;
    return this;
  }

  public GetIncome setLimit(@Nullable Integer limit) {
    this.limit = limit;
    return this;
  }

  public GetIncome setRecvWindow(@Nullable Long recvWindow) {
    this.recvWindow = recvWindow;
    return this;
  }

  @Override
  protected RestMethod getMethod() {
    return GET;
  }

  @Override
  protected Class<Response> getResponseType() {
    return Response.class;
  }

  @Override
  protected String getEndpointPath() {
    return "/fapi/v1/income";
  }

  @Override
  protected RestParams getParams() {
    RestParams.Builder builder = RestParams.newBuilder();

    if (symbol != null) {
      builder.add("symbol", symbol);
    }
    if (incomeType != null) {
      builder.add("incomeType", incomeType);
    }
    if (startTime != null) {
      builder.add("startTime", startTime);
    }
    if (endTime != null) {
      builder.add("endTime", endTime);
    }
    if (page != null) {
      builder.add("page", page);
    }
    if (limit != null) {
      if (limit > MAX_LIMIT) {
        throw new IllegalArgumentException("limit must not exceed " + MAX_LIMIT);
      }
      builder.add("limit", limit);
    }
    if (recvWindow != null) {
      builder.add("recvWindow", recvWindow);
    }

    builder.add("timestamp", getMillis());

    return builder.build();
  }

  @NotThreadSafe
  public static final class Response extends ArrayList<_Income> {}
}

package io.contek.invoker.binancelinear.api.rest.user;

import io.contek.invoker.binancelinear.api.common._Order;
import io.contek.invoker.binancelinear.api.rest.user.PutOrder.Response;
import io.contek.invoker.commons.actor.IActor;
import io.contek.invoker.commons.rest.RestContext;
import io.contek.invoker.commons.rest.RestMethod;
import io.contek.invoker.commons.rest.RestParams;

import javax.annotation.concurrent.NotThreadSafe;
import java.util.Objects;

import static io.contek.invoker.commons.rest.RestMethod.PUT;

/**
 * Modifies the price and quantity of an open LIMIT order. The exchange cancels the order instead
 * when it is partially filled and the new quantity is not above the executed quantity, or when it
 * is GTX and the new price would match immediately.
 */
@NotThreadSafe
public final class PutOrder extends UserRestRequest<Response> {

  private String symbol;
  private Long orderId;
  private String origClientOrderId;
  private String side;
  private String quantity;
  private String price;
  private boolean reduceOnly = false;

  PutOrder(IActor actor, RestContext context) {
    super(actor, context);
  }

  public PutOrder setSymbol(String symbol) {
    this.symbol = symbol;
    return this;
  }

  public PutOrder setOrderId(Long orderId) {
    this.orderId = orderId;
    return this;
  }

  public PutOrder setOrigClientOrderId(String origClientOrderId) {
    this.origClientOrderId = origClientOrderId;
    return this;
  }

  public PutOrder setSide(String side) {
    this.side = side;
    return this;
  }

  public PutOrder setQuantity(String quantity) {
    this.quantity = quantity;
    return this;
  }

  public PutOrder setPrice(String price) {
    this.price = price;
    return this;
  }

  public PutOrder setReduceOnly(boolean reduceOnly) {
    this.reduceOnly = reduceOnly;
    return this;
  }

  @Override
  protected Class<Response> getResponseType() {
    return Response.class;
  }

  @Override
  protected RestMethod getMethod() {
    return PUT;
  }

  @Override
  protected String getEndpointPath() {
    return "/fapi/v1/order";
  }

  @Override
  protected RestParams getParams() {
    RestParams.Builder builder = RestParams.newBuilder();

    Objects.requireNonNull(symbol);
    builder.add("symbol", symbol);

    if (orderId == null && origClientOrderId == null) {
      throw new IllegalArgumentException();
    }
    if (orderId != null) {
      builder.add("orderId", orderId);
    }
    if (origClientOrderId != null) {
      builder.add("origClientOrderId", origClientOrderId);
    }

    Objects.requireNonNull(side);
    builder.add("side", side);

    Objects.requireNonNull(quantity);
    builder.add("quantity", quantity);

    Objects.requireNonNull(price);
    builder.add("price", price);

    // Validation only: true skips min notional for a reduce-only order and is rejected (-5047)
    // for any other; it never changes the order's reduceOnly flag.
    if (reduceOnly) {
      builder.add("reduceOnly", reduceOnly);
    }

    builder.add("timestamp", getMillis());

    return builder.build();
  }

  @NotThreadSafe
  public static final class Response extends _Order {}
}

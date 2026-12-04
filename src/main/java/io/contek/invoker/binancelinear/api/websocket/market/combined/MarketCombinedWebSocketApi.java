package io.contek.invoker.binancelinear.api.websocket.market.combined;

import io.contek.invoker.binancelinear.api.websocket.WebSocketRequestIdGenerator;
import io.contek.invoker.binancelinear.api.websocket.market.IMarketWebSocketApi;
import io.contek.invoker.commons.actor.IActor;
import io.contek.invoker.commons.websocket.*;
import io.contek.invoker.security.ICredential;

import javax.annotation.Nullable;
import javax.annotation.concurrent.ThreadSafe;
import java.util.HashMap;
import java.util.Map;

import static io.contek.invoker.binancelinear.api.websocket.common.constants.WebSocketRoutes.MARKET;
import static io.contek.invoker.binancelinear.api.websocket.common.constants.WebSocketRoutes.PUBLIC;

@ThreadSafe
public final class MarketCombinedWebSocketApi extends BaseWebSocketApi
    implements IMarketWebSocketApi {

  private final WebSocketContext context;
  private final MarketCombinedEndpoint publicEndpoint;
  private final WebSocketRequestIdGenerator requestIdGenerator = new WebSocketRequestIdGenerator();

  private final Map<BookTickerChannel.Id, BookTickerChannel> bookTickerChannels = new HashMap<>();
  private final Map<TradeChannel.Id, TradeChannel> tradeChannels = new HashMap<>();
  private final Map<AggTradeChannel.Id, AggTradeChannel> aggTradeChannels = new HashMap<>();
  private final Map<DepthDiffChannel.Id, DepthDiffChannel> depthDiffChannels = new HashMap<>();
  private final Map<DepthPartialChannel.Id, DepthPartialChannel> depthPartialChannels =
      new HashMap<>();
  private final Map<ForceOrderChannel.Id, ForceOrderChannel> forceOrderChannels = new HashMap<>();

  public MarketCombinedWebSocketApi(IActor actor, WebSocketContext context) {
    super(
        actor,
        MarketCombinedMessageParser.getInstance(),
        IWebSocketAuthenticator.noOp(),
        IWebSocketLiveKeeper.noOp());
    this.context = context;
    publicEndpoint = new MarketCombinedEndpoint(actor, context, PUBLIC);
  }

  @Override
  public BookTickerChannel getBookTickerChannel(String symbol) {
    synchronized (bookTickerChannels) {
      return bookTickerChannels.computeIfAbsent(
          BookTickerChannel.Id.of(symbol),
          k -> {
            BookTickerChannel result = new BookTickerChannel(k, requestIdGenerator);
            publicEndpoint.attach(result);
            return result;
          });
    }
  }

  @Override
  public TradeChannel getTradeChannel(String symbol) {
    synchronized (tradeChannels) {
      return tradeChannels.computeIfAbsent(
          TradeChannel.Id.of(symbol),
          k -> {
            TradeChannel result = new TradeChannel(k, requestIdGenerator);
            publicEndpoint.attach(result);
            return result;
          });
    }
  }

  @Override
  public AggTradeChannel getAggTradeChannel(String symbol) {
    synchronized (aggTradeChannels) {
      return aggTradeChannels.computeIfAbsent(
          AggTradeChannel.Id.of(symbol),
          k -> {
            AggTradeChannel result = new AggTradeChannel(k, requestIdGenerator);
            attach(result);
            return result;
          });
    }
  }

  @Override
  public DepthDiffChannel getDepthDiffChannel(String symbol, String interval) {
    synchronized (depthDiffChannels) {
      return depthDiffChannels.computeIfAbsent(
          DepthDiffChannel.Id.of(symbol, interval),
          k -> {
            DepthDiffChannel result = new DepthDiffChannel(k, requestIdGenerator);
            publicEndpoint.attach(result);
            return result;
          });
    }
  }

  @Override
  public DepthPartialChannel getDepthPartialChannel(
      String symbol, int levels, @Nullable String interval) {
    synchronized (depthPartialChannels) {
      return depthPartialChannels.computeIfAbsent(
          DepthPartialChannel.Id.of(symbol, levels, interval),
          k -> {
            DepthPartialChannel result = new DepthPartialChannel(k, requestIdGenerator);
            publicEndpoint.attach(result);
            return result;
          });
    }
  }

  @Override
  public ForceOrderChannel getForceOrderChannel(String symbol) {
    synchronized (forceOrderChannels) {
      return forceOrderChannels.computeIfAbsent(
          ForceOrderChannel.Id.of(symbol),
          k -> {
            ForceOrderChannel result = new ForceOrderChannel(k, requestIdGenerator);
            attach(result);
            return result;
          });
    }
  }

  @Override
  protected WebSocketCall createCall(ICredential credential) {
    return WebSocketCall.fromUrl(context.getBaseUrl() + MARKET + "/stream");
  }

  @Override
  protected void checkErrorMessage(AnyWebSocketMessage message) throws WebSocketRuntimeException {
    checkError(message);
  }

  /** Book ticker and depth channels connect through {@link #publicEndpoint}, which closes with this API. */
  @Override
  protected void afterClose() {
    publicEndpoint.close();
  }

  static void checkError(AnyWebSocketMessage message) throws WebSocketRuntimeException {
    if (message instanceof WebSocketCommandConfirmation response && response.code != null) {
      throw new WebSocketIllegalMessageException(
          "Binance WebSocket error " + response.code + ": " + response.msg);
    }
  }
}

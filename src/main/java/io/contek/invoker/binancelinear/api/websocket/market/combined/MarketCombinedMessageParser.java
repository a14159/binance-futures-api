package io.contek.invoker.binancelinear.api.websocket.market.combined;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import io.contek.invoker.binancelinear.api.websocket.market.BookTickerEvent;
import io.contek.invoker.commons.websocket.AnyWebSocketMessage;
import io.contek.invoker.commons.websocket.IWebSocketComponent;
import io.contek.invoker.commons.websocket.WebSocketTextMessageParser;

import javax.annotation.concurrent.Immutable;

import static io.contek.invoker.binancelinear.api.websocket.common.constants.WebSocketChannelKeys.*;

@Immutable
final class MarketCombinedMessageParser extends WebSocketTextMessageParser {

  private static final String STREAM_PREFIX = "{\"stream\":\"";

  static MarketCombinedMessageParser getInstance() {
    return MarketCombinedMessageParser.InstanceHolder.INSTANCE;
  }

  @Override
  public void register(IWebSocketComponent component) {}

  @Override
  protected AnyWebSocketMessage fromText(String text) {
    Class<? extends AnyWebSocketMessage> type = findMessageType(text);
    if (type != null) {
      return JSON.parseObject(text, type);
    }
    JSONObject json = JSON.parseObject(text);
    if (json.containsKey("id") || json.containsKey("code")) {
      return toRequestConfirmation(json);
    }
    if (json.containsKey("stream")) {
      return toStreamData(json);
    }
    return toBookTicker(json);
  }

  private AnyWebSocketMessage toRequestConfirmation(JSONObject obj) {
    return obj.toJavaObject(WebSocketCommandConfirmation.class);
  }

  private AnyWebSocketMessage toStreamData(JSONObject obj) {
    String stream = obj.getString("stream");
    Class<? extends AnyWebSocketMessage> type = findMessageType(stream, 0, stream.length());
    if (type == null) {
      throw new IllegalStateException(stream);
    }
    return obj.toJavaObject(type);
  }

  /**
   * Returns the message class of a stream message that starts the way Binance writes them, as {@code {"stream":"} and
   * the stream name, so it is parsed once straight into that class. Returns null for any other text, as for command
   * confirmations and errors, which takes the JSON tree path.
   */
  private static Class<? extends AnyWebSocketMessage> findMessageType(String text) {
    if (!text.startsWith(STREAM_PREFIX)) {
      return null;
    }
    int from = STREAM_PREFIX.length();
    int end = text.indexOf('"', from);
    return end < 0 ? null : findMessageType(text, from, end);
  }

  /** Returns the message class for the stream name between from and end, or null if it has no known type. */
  private static Class<? extends AnyWebSocketMessage> findMessageType(String text, int from, int end) {
    int typeOffset = text.indexOf('@', from, end) + 1;
    if (typeOffset == 0) {
      return null;
    }
    if (hasType(text, typeOffset, end, _bookTicker)) {
      return BookTickerChannel.Message.class;
    }
    if (hasType(text, typeOffset, end, _trade)) {
      return TradeChannel.Message.class;
    }
    if (hasType(text, typeOffset, end, _aggTrade)) {
      return AggTradeChannel.Message.class;
    }
    if (hasType(text, typeOffset, end, _depth)) {
      return DepthDiffChannel.Message.class;
    }
    if (hasType(text, typeOffset, end, _depth5)
        || hasType(text, typeOffset, end, _depth10)
        || hasType(text, typeOffset, end, _depth20)) {
      return DepthPartialChannel.Message.class;
    }
    if (hasType(text, typeOffset, end, _forceOrder)) {
      return ForceOrderChannel.Message.class;
    }
    return null;
  }

  private static boolean hasType(String text, int typeOffset, int end, String type) {
    int typeEnd = typeOffset + type.length();
    return typeEnd <= end
        && text.startsWith(type, typeOffset)
        && (typeEnd == end || text.charAt(typeEnd) == '@');
  }

  private AnyWebSocketMessage toBookTicker(JSONObject obj) {
    return obj.toJavaObject(BookTickerEvent.class);
  }

  private MarketCombinedMessageParser() {}

  @Immutable
  private static class InstanceHolder {

    private static final MarketCombinedMessageParser INSTANCE = new MarketCombinedMessageParser();

    private InstanceHolder() {}
  }
}

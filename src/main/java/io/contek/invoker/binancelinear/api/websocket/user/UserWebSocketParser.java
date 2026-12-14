package io.contek.invoker.binancelinear.api.websocket.user;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import io.contek.invoker.binancelinear.api.websocket.common.WebSocketEventData;
import io.contek.invoker.binancelinear.api.websocket.user.constants.UserEventTypeKeys;
import io.contek.invoker.commons.websocket.IWebSocketComponent;
import io.contek.invoker.commons.websocket.WebSocketTextMessageParser;

import javax.annotation.concurrent.Immutable;
import javax.annotation.concurrent.ThreadSafe;

@ThreadSafe
public final class UserWebSocketParser extends WebSocketTextMessageParser {

  private static final String EVENT_PREFIX = "{\"e\":\"";

  static UserWebSocketParser getInstance() {
    return UserWebSocketParser.InstanceHolder.INSTANCE;
  }

  @Override
  public void register(IWebSocketComponent component) {}

  @Override
  public WebSocketEventData fromText(String text) {
    // An event that starts the way Binance writes them is parsed once, straight into its class, or not at all if no
    // channel takes its type. Any other text takes the JSON tree path.
    if (text.startsWith(EVENT_PREFIX)) {
      int from = EVENT_PREFIX.length();
      int end = text.indexOf('"', from);
      if (end >= 0) {
        Class<? extends WebSocketEventData> type = findEventType(text, from, end);
        return type == null ? IgnoredEvent.INSTANCE : JSON.parseObject(text, type);
      }
    }

    JSONObject json = JSON.parseObject(text);
    if (json.containsKey("e")) {
      return toUserData(json);
    }

    throw new IllegalStateException(text);
  }

  private WebSocketEventData toUserData(JSONObject obj) {
    String eventType = obj.getString("e");
    Class<? extends WebSocketEventData> type = findEventType(eventType, 0, eventType.length());
    return type == null ? IgnoredEvent.INSTANCE : obj.toJavaObject(type);
  }

  /** Returns the class for the event type between from and end, or null if no channel takes it. */
  private static Class<? extends WebSocketEventData> findEventType(String text, int from, int end) {
    if (isType(text, from, end, UserEventTypeKeys._ORDER_TRADE_UPDATE)) {
      return OrderUpdateChannel.Data.class;
    }
    if (isType(text, from, end, UserEventTypeKeys._ACCOUNT_UPDATE)) {
      return AccountUpdateChannel.Data.class;
    }
    if (isType(text, from, end, UserEventTypeKeys._ACCOUNT_CONFIG_UPDATE)) {
      return AccountConfigUpdateChannel.Data.class;
    }
    if (isType(text, from, end, UserEventTypeKeys._MARGIN_CALL)) {
      return MarginCallChannel.Data.class;
    }
    if (isType(text, from, end, UserEventTypeKeys._listenKeyExpired)) {
      return UserDataStreamExpiredEvent.class;
    }
    return null;
  }

  private static boolean isType(String text, int from, int end, String type) {
    return end - from == type.length() && text.startsWith(type, from);
  }

  private UserWebSocketParser() {}

  private static final class IgnoredEvent extends WebSocketEventData {

    private static final IgnoredEvent INSTANCE = new IgnoredEvent();

    private IgnoredEvent() {}
  }

  @Immutable
  private static class InstanceHolder {

    private static final UserWebSocketParser INSTANCE = new UserWebSocketParser();

    private InstanceHolder() {}
  }
}

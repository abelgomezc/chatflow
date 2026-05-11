package com.chatflow.presence.service;

import java.util.List;
import java.util.Map;

public interface PresenceService {

    void setOnline(Long userId);

    void setOffline(Long userId);

    void refreshPresence(Long userId);

    boolean isOnline(Long userId);

    Map<Long, Boolean> getOnlineStatus(List<Long> userIds);
}

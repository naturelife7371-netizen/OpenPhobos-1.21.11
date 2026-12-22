package org.earthhack.ducks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.text.ClickEvent;

public final class IClickEvent {
   private static final Map<ClickEvent, List<Runnable>> CALLBACKS = Collections.synchronizedMap(new IdentityHashMap<>());

   public static void addCallback(ClickEvent event, Runnable runnable) {
      CALLBACKS.computeIfAbsent(event, key -> new ArrayList<>()).add(runnable);
   }

   public static List<Runnable> getCallbacks(ClickEvent event) {
      List<Runnable> list = CALLBACKS.get(event);
      return list == null ? Collections.emptyList() : list;
   }

   private IClickEvent() {
   }
}

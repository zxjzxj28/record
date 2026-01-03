package edu.zju.record.listener;

import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;

public class MyAccessibilityDelegate extends View.AccessibilityDelegate {

    @Override
    public boolean onRequestSendAccessibilityEvent(ViewGroup viewGroup, View child, AccessibilityEvent event) {

        if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED) {
            //Do stuff in here!  Maybe also do different stuff when focus is cleared!
        }

        return super.onRequestSendAccessibilityEvent(viewGroup, child, event);
    }


}

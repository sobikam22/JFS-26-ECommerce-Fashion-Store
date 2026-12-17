
package com.hcl.notification.scope;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class PrototypeTracker {

    public PrototypeTracker() {
        System.out.println("Prototype object created");
    }
}

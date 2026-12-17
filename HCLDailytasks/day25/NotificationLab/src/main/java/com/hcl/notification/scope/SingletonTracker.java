
package com.hcl.notification.scope;

import org.springframework.stereotype.Component;

@Component
public class SingletonTracker {

    public SingletonTracker() {
        System.out.println("Singleton object created");
    }
}

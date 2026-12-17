
package com.hcl.notification.scope;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Service
public class ScopeDemo {

    private final ApplicationContext context;

    public ScopeDemo(ApplicationContext context) {
        this.context = context;
    }

    public void demonstrateScopes() {

        System.out.println("\n--- SINGLETON SCOPE ---");

        SingletonTracker s1 =
                context.getBean(SingletonTracker.class);

        SingletonTracker s2 =
                context.getBean(SingletonTracker.class);

        System.out.println(
                "Singleton 1: " +
                System.identityHashCode(s1)
        );

        System.out.println(
                "Singleton 2: " +
                System.identityHashCode(s2)
        );

        System.out.println(
                "Same object: " + (s1 == s2)
        );

        System.out.println("\n--- PROTOTYPE SCOPE ---");

        PrototypeTracker p1 =
                context.getBean(PrototypeTracker.class);

        PrototypeTracker p2 =
                context.getBean(PrototypeTracker.class);

        System.out.println(
                "Prototype 1: " +
                System.identityHashCode(p1)
        );

        System.out.println(
                "Prototype 2: " +
                System.identityHashCode(p2)
        );

        System.out.println(
                "Same object: " + (p1 == p2)
        );
    }
}

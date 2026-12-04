module SavoriaRestaurant {
    requires java.desktop;
    requires org.junit.jupiter.api;

    exports restaurant;
    exports testing;

    opens testing to org.junit.platform.commons;
}

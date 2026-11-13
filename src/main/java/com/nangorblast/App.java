package com.nangorblast;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point Nangor Blast.
 * Saat ini hanya memastikan build, run, dan logging berjalan. Isi game dirakit di sini oleh Yubi.
 */
public final class App {

    private static final Logger log = LoggerFactory.getLogger(App.class);

    private App() {
    }

    public static void main(String[] args) {
        Thread.currentThread().setName("main");
        log.info("Nangor Blast dimulai");
        System.out.println("Nangor Blast - template siap. Lihat README untuk pembagian package.");
    }
}

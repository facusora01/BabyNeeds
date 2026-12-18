package com.babyneeds;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

/** The mod's id and log, shared by every loader. Each loader has its own entry point. */
public final class BabyNeeds {
    public static final String MODID = "babyneeds";
    public static final Logger LOGGER = LogUtils.getLogger();

    /**
     * Farm animals have no attack damage in vanilla, because they never attack. A mother defending
     * her baby needs some, or her charge is a shove with no consequence at all. Each loader adds
     * this to every living entity type that lacks the attribute.
     */
    public static final double ANIMAL_ATTACK_DAMAGE = 2.0;

    private BabyNeeds() {
    }
}

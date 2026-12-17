package dev.atomvyn.atomplus.client.perf;

// Ported from Argentum (ParticleMixin) with permission from rdh
public final class ParticleSectionVisibility {
    private ParticleSectionVisibility() {
    }

    public interface Access {
        long atomplus$sectionVisibleTick();

        void atomplus$sectionVisibleTick(long tick);
    }
}

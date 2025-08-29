package net.bzethmayr.lopitol.types.time;

import net.zethmayr.fungu.fields.HasX;

import java.time.Instant;

public interface HasEnd extends HasX {
    Instant getEnd();
}

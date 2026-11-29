package de.joernott.yacc.core.roof;

/**
 * The corner shapes of a roof block, like the shapes of stairs. For a roof whose high side is north: an outer
 * corner is high only in the north-west (left) or north-east (right) corner and slopes down to two sides, an inner
 * corner is high along the north side and the west (left) or east (right) side.
 */
public enum RoofCorner {
    STRAIGHT,
    INNER_LEFT,
    INNER_RIGHT,
    OUTER_LEFT,
    OUTER_RIGHT
}

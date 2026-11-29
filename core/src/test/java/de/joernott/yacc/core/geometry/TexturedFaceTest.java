package de.joernott.yacc.core.geometry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TexturedFaceTest {
    private static final double E = 1e-6;

    @Test
    void facesBeyondTheBlockKeepTheirTexture() {
        // A face above the block (a ridge tile): moved down by a block in the texture instead of clamped onto its edge
        Face face = Face.of(
                "slope", null, new Vec3(0, 1.0, 1), new Vec3(1, 1.0, 1), new Vec3(1, 1.25, 1), new Vec3(0, 1.25, 1));
        TexturedFace textured = TexturedFace.of(face, 0, false);
        double min =
                textured.uvs().stream().mapToDouble(TexturedFace.Uv::v).min().orElseThrow();
        double max =
                textured.uvs().stream().mapToDouble(TexturedFace.Uv::v).max().orElseThrow();
        assertEquals(0.25, max - min, E);
        assertEquals(0.75, min, E);
    }

    @Test
    void facesAcrossTheBlockBoundaryKeepTheirTexture() {
        Face face = Face.of(
                "slope",
                null,
                new Vec3(0.75, 0, 1),
                new Vec3(1.25, 0, 1),
                new Vec3(1.25, 0.5, 1),
                new Vec3(0.75, 0.5, 1));
        TexturedFace textured = TexturedFace.of(face, 0, false);
        double min =
                textured.uvs().stream().mapToDouble(TexturedFace.Uv::u).min().orElseThrow();
        double max =
                textured.uvs().stream().mapToDouble(TexturedFace.Uv::u).max().orElseThrow();
        assertEquals(0, min, E);
        assertEquals(0.5, max, E);
    }

    @Test
    void facesInsideTheBlockAreUnchanged() {
        Face face =
                Face.of("slope", null, new Vec3(0, 0, 1), new Vec3(1, 0, 1), new Vec3(1, 0.5, 1), new Vec3(0, 0.5, 1));
        TexturedFace textured = TexturedFace.of(face, 0, false);
        assertEquals(1, textured.uvs().get(0).v(), E);
        assertEquals(0.5, textured.uvs().get(2).v(), E);
    }
}

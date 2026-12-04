package com.walleditor.validation;

/**
 * Параметры стены в том виде, в каком их ввёл пользователь в диалоге.
 * Все размеры заданы в единицах {@link #getUnit()}.
 */
public final class WallParameters {
    private Material material;
    private LengthUnit unit = LengthUnit.MILLIMETERS;
    private double thickness;
    private double height;
    private double length;
    private double openingsWidth;
    private boolean loadBearing;

    public Material getMaterial() { return material; }
    public WallParameters setMaterial(Material material) { this.material = material; return this; }

    public LengthUnit getUnit() { return unit; }
    public WallParameters setUnit(LengthUnit unit) { this.unit = unit; return this; }

    public double getThickness() { return thickness; }
    public WallParameters setThickness(double thickness) { this.thickness = thickness; return this; }

    public double getHeight() { return height; }
    public WallParameters setHeight(double height) { this.height = height; return this; }

    public double getLength() { return length; }
    public WallParameters setLength(double length) { this.length = length; return this; }

    public double getOpeningsWidth() { return openingsWidth; }
    public WallParameters setOpeningsWidth(double openingsWidth) { this.openingsWidth = openingsWidth; return this; }

    public boolean isLoadBearing() { return loadBearing; }
    public WallParameters setLoadBearing(boolean loadBearing) { this.loadBearing = loadBearing; return this; }
}

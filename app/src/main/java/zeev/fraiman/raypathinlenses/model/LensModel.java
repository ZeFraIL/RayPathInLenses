package zeev.fraiman.raypathinlenses.model;

public class LensModel {
    private float focalLength; // f
    private float objectDistance; // u
    private float objectHeight; // h_o
    private String lensType; // "converging" or "diverging"

    private float imageDistance; // v
    private float imageHeight; // h_i
    private float magnification; // M

    public LensModel(float focalLength, float objectDistance, float objectHeight, String lensType) {
        this.focalLength = focalLength;
        this.objectDistance = objectDistance;
        this.objectHeight = objectHeight;
        this.lensType = lensType;
    }

    // Getters
    public float getFocalLength() {
        return focalLength;
    }

    public float getObjectDistance() {
        return objectDistance;
    }

    public float getObjectHeight() {
        return objectHeight;
    }

    public String getLensType() {
        return lensType;
    }

    public float getImageDistance() {
        return imageDistance;
    }

    public float getImageHeight() {
        return imageHeight;
    }

    public float getMagnification() {
        return magnification;
    }

    // Setters
    public void setFocalLength(float focalLength) {
        this.focalLength = focalLength;
    }

    public void setObjectDistance(float objectDistance) {
        this.objectDistance = objectDistance;
    }

    public void setObjectHeight(float objectHeight) {
        this.objectHeight = objectHeight;
    }

    public void setLensType(String lensType) {
        this.lensType = lensType;
    }

    public void setImageDistance(float imageDistance) {
        this.imageDistance = imageDistance;
    }

    public void setImageHeight(float imageHeight) {
        this.imageHeight = imageHeight;
    }

    public void setMagnification(float magnification) {
        this.magnification = magnification;
    }
}

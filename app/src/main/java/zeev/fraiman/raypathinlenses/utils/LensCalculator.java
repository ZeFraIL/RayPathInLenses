package zeev.fraiman.raypathinlenses.utils;

import zeev.fraiman.raypathinlenses.model.LensModel;

public class LensCalculator {

    public static LensModel calculate(LensModel model) {
        float f = model.getFocalLength();
        float u = model.getObjectDistance();
        String type = model.getLensType();

        // For a diverging lens, focal length is negative
        if ("diverging".equals(type)) {
            f = -f;
        }

        float imageDistance;
        // Check for the case where the object is at the focal point
        if (Math.abs(u - f) < 1e-9) {
            imageDistance = Float.POSITIVE_INFINITY;
        } else {
            imageDistance = 1.0f / (1.0f / f - 1.0f / u);
        }

        model.setImageDistance(imageDistance);

        if (Float.isInfinite(imageDistance)) {
            model.setImageHeight(Float.POSITIVE_INFINITY);
            model.setMagnification(Float.POSITIVE_INFINITY);
        } else {
            float magnification = -imageDistance / u;
            float imageHeight = magnification * model.getObjectHeight();
            model.setImageHeight(imageHeight);
            model.setMagnification(magnification);
        }

        return model;
    }
}

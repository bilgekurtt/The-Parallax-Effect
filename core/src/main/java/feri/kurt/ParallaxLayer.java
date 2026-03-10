package feri.kurt;

import com.badlogic.gdx.graphics.Texture;

public class ParallaxLayer {
    Texture texture;
    float parallaxSpeed; //parallax factor (0.0 = static, 1.0 = moves with camera)

    public ParallaxLayer(Texture texture, float parallaxSpeed) {
        this.texture = texture;
        this.parallaxSpeed = parallaxSpeed;
    }
}


package interfacegrafica;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Sprites {
    public static BufferedImage spritePlayer;
    public static BufferedImage spriteComum;
    public static BufferedImage spriteRastreador;
    public static BufferedImage spriteSabotador;
    public static BufferedImage spriteVida;
    public static BufferedImage spriteRaio;
    public static BufferedImage spriteBS;
    public static BufferedImage spriteSaida;
    
    public static void carregarSprites(){
        try {
            spritePlayer = ImageIO.read(new File("src/Imagens/Player.png"));
            spriteComum = ImageIO.read(new File("src/Imagens/Normal.png"));
            spriteRastreador = ImageIO.read(new File("src/Imagens/Rastreador.png"));
            spriteSabotador = ImageIO.read(new File("src/Imagens/Sabotador.png"));
            spriteVida = ImageIO.read(new File("src/Imagens/VIDA.png"));
            spriteRaio = ImageIO.read(new File("src/Imagens/RAIO.png"));
            spriteBS = ImageIO.read(new File("src/Imagens/BS.png"));
            spriteSaida = ImageIO.read(new File("src/Imagens/SAIDA.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

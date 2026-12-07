package interfacegrafica;

import Exceçoes.LimiteDeBombasAtingido;
import Exceçoes.MovimentoInvalido;
import static interfacegrafica.Sprites.carregarSprites;
import static interfacegrafica.Sprites.spritePlayer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.*;
import model.Comum;
import model.Rastreador;
import model.Sabotador;
import model.Principal;
import model.Bomba;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;
import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import jogo.GerenciarArquivos;
import jogo.SessaoJogo;
import model.Caixas;
import model.Inimigo;
import model.Personagem;

public class JanelaJogo extends JPanel{
    private Principal jogador = SessaoJogo.getInstance().getJogadorAtual();
    private static final int LINHAS = 21;
    private static final int COLUNAS = 21;
    private static final int CELULA = 50;
    private final int[][] mapa = new int[LINHAS][COLUNAS];
    private int jogadorLinha = 1;
    private int jogadorColuna = 1;
    private int bombaLinha = -1;
    private int bombaColuna = -1;
    private boolean pausado = false;
    private JButton Btpause;
    private Runnable acaoSair;
    
    private Sabotador inimigoS;
    
    Map <String, Bomba> bomba = new LinkedHashMap<>();
    
    ArrayList <Inimigo> inimigosArray = new ArrayList<>();
    
    Map <String, Caixas> caixasMap = new LinkedHashMap<>();
    Map <String, Caixas> PowerUps = new LinkedHashMap<>();
    
    private boolean debug = false;
    private int dicasRestantes = 3;
    
    Set <String> dicasAtivas = new LinkedHashSet<>();
    
    Map <String, Bomba> armadilhas = new LinkedHashMap<>();
        
    public int getJogadorLinha(){
        return jogadorLinha;
    }
    
    public int getJogadorColuna(){
        return jogadorColuna;
    }
    
    public int getBombaLinha(){
        return bombaLinha;
    }
    
    public int getBombaColuna(){
        return bombaColuna;
    }
    
    public JanelaJogo( ) {
        int caixas = 30;
        
        gerarMapa(jogador.getMapa(), caixas);
        
        vincular("UP", -1, 0);
        vincular("DOWN", 1, 0);
        vincular("LEFT", 0, -1);
        vincular("RIGHT", 0, 1);
        vincular("SPACE", 0, 0);
    }
    
    public void gerarMapa(String caminho, int caixas){
        if( caminho == null ){
            throw new IllegalArgumentException( "O mapa não foi encontrado: " + jogador.getMapa() );
        }
        int linha = 0, coluna = 0;
        File arquivo = new File( "src/" + caminho );
        try( Scanner scanner = new Scanner(arquivo) ){
            int inimigos = 0;
            while(scanner.hasNext() && linha < LINHAS ){
                String atual = scanner.next();
                switch( atual ){
                    case "0" -> mapa[linha][coluna] = 0;
                    case "1" -> mapa[linha][coluna] = 1;
                    case "2" -> mapa[linha][coluna] = 2;
                    case "3" -> { 
                        mapa[linha][coluna] = 3; 
                        jogadorLinha = linha;
                        jogadorColuna = coluna;
                    }
                    case "4" -> { //Comum
                        Inimigo novoinimigo = new Comum(linha, coluna, this);
                        inimigosArray.add( inimigos, novoinimigo);
                    }
                    case "5" -> { //Rast
                        Inimigo novoinimigo = new Rastreador(linha, coluna, this);
                        inimigosArray.add( inimigos, novoinimigo);
                    }
                    case "6" -> { //Sab
                        if( jogador.getDificuldade().equals("Normal") ){
                            Sabotador novoinimigo = new Sabotador(linha, coluna, this);
                            inimigosArray.add( inimigos, novoinimigo);
                            inimigoS = novoinimigo; 
                        }
                    }
                    default -> throw new IllegalArgumentException( "Houve um problema na leitura do mapa" );
                }
                coluna++;
                if( coluna == COLUNAS ){
                    coluna = 0;
                    linha++;
                }
            }
        }catch( FileNotFoundException erro ){
            System.out.println("Arquivo não encontrado! Caminho recebido: " + caminho);
        }
        //GERAR CAIXAS
        Random r = new Random();
        while( caixas != 0 ){
            int rlinha = r.nextInt(19) + 1, rcoluna = r.nextInt(19) + 1;
            if( mapa[rlinha][rcoluna] == 0 ){
                boolean emCima = false;
                for( Inimigo i: inimigosArray ){
                    if( rcoluna == i.getX() && rlinha == i.getY() ){
                        emCima = true;
                        break;
                    }
                }
                boolean pertoJogador = 
                        ( rlinha == jogadorLinha && rcoluna == jogadorColuna ) ||
                        ( rlinha == jogadorLinha + 1 && rcoluna == jogadorColuna ) ||
                        ( rlinha == jogadorLinha && rcoluna == jogadorColuna + 1 ) || 
                        ( rlinha == jogadorLinha - 1 && rcoluna == jogadorColuna ) || 
                        ( rlinha == jogadorLinha && rcoluna == jogadorColuna - 1 );
                
                if( emCima == false && pertoJogador == false ){
                    mapa[rlinha][rcoluna] = 2;
                    Caixas novaCaixa = new Caixas( );
                    if( caixas == 1 )
                        novaCaixa.setPowerUp("SAIDA");
                    String senha = rlinha + "|" + rcoluna;
                    caixasMap.put(senha, novaCaixa);
                    caixas--;
                    
                }
            }
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2d = (Graphics2D) g.create();
        
        double Zoom = 1.25;
        
        int larguraPainel = getWidth(), alturaPainel = getHeight();
        int playerPixelX = jogadorColuna * CELULA, playerPixelY = jogadorLinha * CELULA;
        
        int offsetX = (int) ((larguraPainel / 2) - (playerPixelX + CELULA / 2) * Zoom);
        int offsetY = (int) ((alturaPainel / 2) - (playerPixelY + CELULA / 2) * Zoom);
        
        g2d.translate(offsetX, offsetY);
        g2d.scale(Zoom, Zoom);
        
        carregarSprites();
        for (int i = 0; i < LINHAS; i++){
            for (int c = 0; c < COLUNAS; c++){
                int x = c * CELULA;
                int y = i * CELULA;
                
                g2d.setColor(mapa[i][c] == 1 ? Color.DARK_GRAY : 
                        (mapa[i][c] == 2 ? Color.ORANGE : 
                        (mapa[i][c] == 5 ? Color.RED : 
                        new Color(210, 235, 210))));
                
                g2d.fillRect(x,y, CELULA, CELULA);
                g2d.setColor(Color.GRAY);
                g2d.drawRect(x, y, CELULA, CELULA);
                    
                Image sprColetavel;
                switch ( mapa[i][c] ) {
                    case 10 -> sprColetavel = Sprites.spriteVida;
                    case 11 -> sprColetavel = Sprites.spriteRaio;
                    case 12 -> sprColetavel = Sprites.spriteBS;
                    case 100 -> sprColetavel = Sprites.spriteSaida;
                    default -> sprColetavel = null;
                }
                if ( sprColetavel != null ) {
                    g2d.drawImage(sprColetavel, x, y, CELULA, CELULA, this);
                }
            }
        }
        if (debug) {
            for( String chave : caixasMap.keySet() ) {
                desenharPowerUp( g2d , chave );
            }
        }
        if( dicasAtivas.isEmpty() == false ){
            for( String chave : dicasAtivas ) {
                desenharPowerUp( g2d , chave );
            }
        }
        g2d.drawImage(Sprites.spritePlayer, jogadorColuna * CELULA + 3, jogadorLinha * CELULA - 20, CELULA , CELULA + 15, this);
        
        for( Inimigo i : inimigosArray ){
            // inimigo Comum
            if( i instanceof Comum )
            g2d.drawImage(Sprites.spriteComum, i.getX() * CELULA + 3, i.getY() * CELULA - 20, CELULA , CELULA + 15, this);
            else
                // inimigo Rastreador
                if( i instanceof Rastreador )
                g2d.drawImage(Sprites.spriteRastreador, i.getX() * CELULA + 3, i.getY() * CELULA - 20, CELULA , CELULA + 15, this);
                else
                    // inimigo Sabotador
                    if( i instanceof Sabotador )
                    g2d.drawImage(Sprites.spriteSabotador, i.getX() * CELULA + 3, i.getY() * CELULA - 20, CELULA , CELULA + 15, this);
        }
        // Bomba
        g2d.setColor(Color.YELLOW);
        for( Bomba b : bomba.values() )
            g2d.fillOval(b.getColuna() * CELULA + 3, b.getLinha() * CELULA + 3, CELULA - 6, CELULA - 6);
    }
    
    private void desenharPowerUp(Graphics2D g2d, String chave) {
        if (chave == null) {
            return;
        }

        Caixas caixa = caixasMap.get(chave);
        if (caixa == null || caixa.getPowerUp() == null) {
            return;
        }

        String[] partes = chave.split("\\|");
        if (partes.length != 2) {
            return;
        }

        int linhaCaixa = Integer.parseInt(partes[0]);
        int colunaCaixa = Integer.parseInt(partes[1]);

        if (mapa[linhaCaixa][colunaCaixa] == 2) {
            Image sprite = switch (caixa.getPowerUp()) {
                case "VIDA" -> Sprites.spriteVida;
                case "RAIO" -> Sprites.spriteRaio;
                case "BS" -> Sprites.spriteBS;
                case "SAIDA" -> Sprites.spriteSaida;
                default -> null;
            };
            if (sprite != null) {
                int x = colunaCaixa * CELULA;
                int y = linhaCaixa * CELULA;
                g2d.drawImage(sprite, x + 6, y + 6, CELULA - 12, CELULA - 12, this);
            }
        }
    }
    
    private void mover(int di, int dc) throws MovimentoInvalido {
        if (pausado) {
            return;
        }
        int novaLinha = jogadorLinha + di;
        int novaColuna = jogadorColuna + dc;
        if (novaLinha < 0 || novaLinha >= LINHAS || novaColuna < 0 || novaColuna >= COLUNAS) {
            throw new MovimentoInvalido("Não pode se mover para fora do mapa");
        }
        String chaveDestino = novaLinha + "|" + novaColuna;
        if( bomba.containsKey( chaveDestino ) ){
            throw new MovimentoInvalido("Há uma bomba na frente");
        }
        if (armadilhas.containsKey( chaveDestino ) ) {
            detonarArmadilha(novaLinha, novaColuna);
            return;
        }
        if (mapa[novaLinha][novaColuna] == 1 || mapa[novaLinha][novaColuna] == 2) {
            throw new MovimentoInvalido("Há um objeto sólido na frente");
        }
        jogadorLinha = novaLinha;
        jogadorColuna = novaColuna;
        
        //PEga PowerUp
        String chave = jogadorLinha + "|" + jogadorColuna;
        Caixas drop = PowerUps.remove(chave);
        if( drop != null ){
            if ( drop.getPowerUp().equals( "SAIDA" ) ) {
                avançarFase();
                return;
            }
            drop.upgrade();
            if( drop.getPowerUp().equals( "VIDA" ) )
                atualizarTela();
            if( drop.getPowerUp().equals( "BS" ) )
                atualizarTela();  
            mapa[jogadorLinha][jogadorColuna] = 0;
        }
        repaint();
        
        //Verifica dano do inimigo no per
        for( Inimigo i : inimigosArray ){
            if( jogadorLinha == i.getY() && jogadorColuna == i.getX()){
                tratarDano();
                return;
            }
        }
 }

    private void vincular(String tecla, int di, int dc) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla), tecla);
        getActionMap().put(tecla, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (tecla.equals("SPACE")){
                    try{
                        plantarBomba();
                    }catch(LimiteDeBombasAtingido l){
                        return;
                    }
                } else {
                    try{
                        mover(di, dc);
                    }catch( MovimentoInvalido m ){
                        return;
                    }
                }
            }
        });
    }

    public void sabotarBomba(int linha, int coluna) {
        if( inimigoS != null ){
            String senha = linha + "|" + coluna;
            Bomba b = bomba.get( senha );
            if( b == null )
                return;
                
            long decorrido = System.currentTimeMillis() - b.getTempoCriaçao();
            
            if( decorrido <= 2500 ){
                b.cancelar();
                bomba.remove( senha );
                
                if (bombaLinha == linha && bombaColuna == coluna) {
                    bombaLinha = -1;
                    bombaColuna = -1;
                }
                
                Random r = new Random();
                int obstaculo = r.nextInt( 2 ) + 1;
                b.setTrap( true );
                b.setCamuflagem( obstaculo );
                mapa[ linha ][ coluna ] = obstaculo;
                armadilhas.put(linha + "|" + coluna, b);
                repaint();
            }
        }
    }
    
    public void plantarBomba() throws LimiteDeBombasAtingido{
        if (pausado) {
            return;
        }
        String senha = jogadorLinha + "|" + jogadorColuna;
        
        if (bomba.containsKey(senha)) {
            return;
        }
        
        if( bomba.size() >= jogador.getQuantidadeBombasSimultâneas() ){
            throw new LimiteDeBombasAtingido("A quantidade máxima de bombas foi atingida");
        }

        Runnable explodir = () -> {
            Bomba b = bomba.remove( senha );
            int l = b.getLinha(), c =  b.getColuna();  
            
            mapa[l][c] = 5;

            int esquerda = b.getColuna() - jogador.getRaioDeExplosão();
            for ( int j = c - 1 ; j >= esquerda; j-- ){
                if( mapa[l][j] == 2 ){
                    mapa[l][j] = 5;
                    jogador.somarPontos( 20 );
                    atualizarTela();
                    droparPowerUp( l , j );
                    break;
                }
                if (armadilhas.containsKey(l + "|" + j)) {
                    detonarArmadilha(l, j);
                    break;
                }
                if ( mapa[l][j] == 1 )
                    break;
                else {
                        mapa[l][j] = 5;
                }
            }

            int direita = b.getColuna() + jogador.getRaioDeExplosão();
            for ( int j = c + 1 ; j <= direita; j++ ){
                if( mapa[l][j] == 2 ){
                    mapa[l][j] = 5;
                    jogador.somarPontos( 20 );
                    atualizarTela();
                    droparPowerUp( l , j );
                    break;
                }
                if (armadilhas.containsKey(l + "|" + j)) {
                    detonarArmadilha(l, j);
                    break;
                }
                if ( mapa[l][j] == 1 )
                    break;
                else {
                        mapa[l][j] = 5;
                }
            }

            int cima = b.getLinha() - jogador.getRaioDeExplosão();
            for ( int i = l - 1 ; i >= cima; i-- ){
                if( mapa[i][c] == 2 ){
                    mapa[i][c] = 5;
                    jogador.somarPontos( 20 );
                    atualizarTela();
                    droparPowerUp( i , c );
                    break;
                }
                if (armadilhas.containsKey(i + "|" + c)) {
                    detonarArmadilha(i, c);
                    break;
                }
                if ( mapa[i][c] == 1 )
                    break;
                else {
                        mapa[i][c] = 5;
                }
            }

            int baixo = b.getLinha() + jogador.getRaioDeExplosão();
            for ( int i = l + 1 ; i <= baixo; i++ ){
                if( mapa[i][c] == 2 ){
                    mapa[i][c] = 5;
                    jogador.somarPontos( 20 );
                    atualizarTela();
                    droparPowerUp( i , c );
                    break;
                }
                if (armadilhas.containsKey(i + "|" + c)) {
                    detonarArmadilha(i, c);
                    break;
                }
                if ( mapa[i][c] == 1 )
                    break;
                else {
                        mapa[i][c] = 5;
                }
            }
            
            
            //Sistema de dano inimigos
            for( int i = inimigosArray.size() - 1; i >= 0; i-- ){
                Inimigo inimigo = inimigosArray.get(i);
                
                if( mapa[inimigo.getY()][inimigo.getX()] == 5){
                    Personagem p = (Personagem) inimigo;
                    p.setVida( p.getVida() - 1 );
                    if( p.getVida() == 0){
                        inimigo.pararMovimento();
                        inimigosArray.remove(i);
                        jogador.somarPontos( 100 );
                        atualizarTela();
                    }
                }
                    
            }
            
            //Dano no personagem
            if( mapa[jogadorLinha][jogadorColuna] == 5){
                tratarDano();
            }
            
            // reinicia depois que a bomba explode
            if (bombaLinha == l && bombaColuna == c) {
                bombaLinha = -1;
                bombaColuna = -1;
            }
            repaint();
            
            Timer fogoTimer = new Timer(1500, f ->{
                for (int i = 0; i < LINHAS; i++){
                    for (int j = 0; j < COLUNAS; j++){
                        if (mapa[i][j] == 5){
                            String s = i + "|" + j;
                            if( PowerUps.containsKey(s) ){
                                mapa[i][j] = switch ( PowerUps.get(s).getPowerUp() ){
                                    case "VIDA" -> 10;
                                    case "RAIO" -> 11;
                                    case "BS" -> 12;
                                    case "SAIDA" -> 100;
                                    default -> 0;
                                };
                            }else{
                                mapa[i][j] = 0;
                            }
                        } 
                    }
                }
                repaint();
            });
            fogoTimer.setRepeats(false);
            fogoTimer.start();
        
        };
        
        Bomba novaBomba = new Bomba( jogadorLinha, jogadorColuna, explodir );
        bombaLinha = jogadorLinha;
        bombaColuna = jogadorColuna;
        bomba.put(senha,novaBomba);
        repaint();
        novaBomba.iniciarThread();
    }
    
    public void droparPowerUp(int x, int y){
        String chave = x +  "|" + y;
        Caixas powerUp = caixasMap.remove( chave );
        if( powerUp.getPowerUp() != null ){
            PowerUps.put( chave, powerUp );
        }//Continuar daqui
            
    }
    
    public boolean podeAndar(int linha, int coluna) {
        if (linha < 0 || linha >= LINHAS || coluna < 0 || coluna >= COLUNAS){
            return false;
        }
        if (bomba.containsKey(linha + "|" + coluna)) {
        return false;
        }
        if( jogadorLinha == linha && jogadorColuna == coluna ){
            if( pausado == false ){
                SwingUtilities.invokeLater( () -> tratarDano() );   
            }
            return true;
        }
        return mapa[linha][coluna] != 1 && mapa[linha][coluna] != 2;
    }
    
    public void tratarDano(){
        if (pausado) {
            return;
        }
        pausado = true;
        
        jogador.tomarDano();
        atualizarTela();
        if( jogador.getVida() <= 0){
            encerrarFase();
            java.awt.Window janelaAtual = SwingUtilities.getWindowAncestor(this);
            janelaAtual.dispose();
            GerenciarArquivos.registrarRanking( jogador );
            TelaSair telaSair = new TelaSair();
            telaSair.setVisible( true );
            telaSair.mudarTexto("Continuar?");
        }
        else
            reiniciarFaseAtual();
    }
    
    public void setAcaoSair(Runnable acaoSair) {
        this.acaoSair = acaoSair;
    }

    public boolean isPausado() {
        return pausado;
    }

    public void pausar() {
        pausado = !pausado;
        if (Btpause != null) {
            Btpause.setText(pausado ? "Continuar" : "Pause");
        }
        if (pausado) {
            for( Inimigo i : inimigosArray ){
                if ( i != null) 
                    i.pausar();
            }
        } else {
            for( Inimigo i : inimigosArray ){
                if (i != null) 
                    i.pausar();
            }
        }

        for (Bomba b : bomba.values() ) {
            b.pausar();
        }

        repaint();
    }

    
    public void encerrarFase() {
        pausado = true;

        for (Bomba b : bomba.values() ) {
            b.cancelar();
        }
        bomba.clear();
        bombaLinha = -1;
        bombaColuna = -1;

        for (Inimigo i : inimigosArray) {
            if (i != null) {
                i.pararMovimento();
            }
        }
        inimigosArray.clear();
        armadilhas.clear();
    }
    
    public void avançarFase() {
        encerrarFase();
        jogador.somarPontos( 300 );
        if ( jogador.getMapa() == null ) {
            System.out.println("Você zerou o jogo!");
            java.awt.Window janelaAtual = SwingUtilities.getWindowAncestor(this);
            if (janelaAtual != null) {
                janelaAtual.dispose();
            }
            return;
        }else switch (jogador.getMapa()) {
            case "Mapas/mapa1.txt" -> {
                jogador.setMapa( "Mapas/mapa2.txt" );
                jogador.setQuantidadeBombasSimultâneas( 1 );
                jogador.setRaioDeExplosão( 2 );
            }
            case "Mapas/mapa2.txt" -> {
                jogador.setMapa("Mapas/mapa3.txt");
                jogador.setQuantidadeBombasSimultâneas( 1 );
                jogador.setRaioDeExplosão( 2 );
            }
            default -> {
                pausado = true;
                java.awt.Window janelaAtual = SwingUtilities.getWindowAncestor(this);
                janelaAtual.dispose();
                GerenciarArquivos.registrarRanking( jogador );
                TelaSair telaSair = new TelaSair();
                telaSair.setVisible( true );
                telaSair.mudarTexto("Você ganhou!");
                return;
            }
        }

        java.awt.Window janelaAtual = SwingUtilities.getWindowAncestor(this);

        SwingUtilities.invokeLater(() -> {
            TelaJogo novaTela = new TelaJogo(); // ou new TelaJogo(jogador) se receber no construtor
            novaTela.setResizable(false);
            novaTela.setLocationRelativeTo(null);
            novaTela.setVisible(true);

            if (janelaAtual != null) {
                janelaAtual.dispose();
            }
        });
        atualizarTela();
    }
    
    public void alterarDebug(){
        this.debug = !this.debug;
        repaint();
    }
    
    public void dica(){
        if( dicasRestantes <= 0 )
            return;
        
        dicasRestantes--;
        dicasAtivas.clear();
        
        int raio = 5;
        int linhaIni = getJogadorLinha() - raio;
        int linhaFim = getJogadorLinha() + raio;
        int colunaIni = getJogadorColuna() - raio;
        int colunaFim = getJogadorColuna() + raio;
        
        for( int l = linhaIni; l <= linhaFim; l++ ){
            for( int c = colunaIni; c <= colunaFim; c++ ){
                try{
                    if( mapa[l][c] == 2 ){
                        String chave = l + "|" + c;
                        Caixas caixa = caixasMap.get( chave );
                        if( caixa.getPowerUp() != null )
                            dicasAtivas.add( chave );
                    }
                } catch ( ArrayIndexOutOfBoundsException e ){
                    continue;
                }
            }
        }
        repaint();
    }
    
    private void atualizarTela(){
        java.awt.Window janela = SwingUtilities.getWindowAncestor(this);
        if( janela instanceof TelaJogo tela ){
            tela.atualizar();
        }
    }
    
    public void reiniciarFaseAtual(){
        encerrarFase();
        jogador.setQuantidadeBombasSimultâneas( 1 );
        jogador.setRaioDeExplosão( 2 );
        
        java.awt.Window janelaAtual = SwingUtilities.getWindowAncestor(this);
        
        TelaJogo novaTela = new TelaJogo();
        novaTela.setResizable( false );
        novaTela.setLocationRelativeTo( null );
        novaTela.setVisible( true );
        
        janelaAtual.dispose();
    }
    
    public void detonarArmadilha( int linha, int coluna ){
        String chave = linha + "|" + coluna;
        Bomba armadilha = armadilhas.remove( chave );
        if ( armadilha == null ) {
            return;
        }
        mapa[ linha ][ coluna ] = 5;
        int l = linha, c =  coluna;  
        
        int esquerda = coluna - 2;
            for ( int j = c - 1 ; j >= esquerda; j-- ){
                if( mapa[l][j] == 2 ){
                    mapa[l][j] = 5;
                    atualizarTela();
                    droparPowerUp( l , j );
                    break;
                }
                if (armadilhas.containsKey(l + "|" + j)) {
                    detonarArmadilha(l, j);
                    break;
                }
                if ( mapa[l][j] == 1 )
                    break;
                else {
                        mapa[l][j] = 5;
                }
            }

            int direita = coluna + 2;
            for ( int j = c + 1 ; j <= direita; j++ ){
                if( mapa[l][j] == 2 ){
                    mapa[l][j] = 5;
                    atualizarTela();
                    droparPowerUp( l , j );
                    break;
                }
                if (armadilhas.containsKey(l + "|" + j)) {
                    detonarArmadilha(l, j);
                    break;
                }
                if ( mapa[l][j] == 1 )
                    break;
                else {
                        mapa[l][j] = 5;
                }
            }

            int cima = linha - 2;
            for ( int i = l - 1 ; i >= cima; i-- ){
                if( mapa[i][c] == 2 ){
                    mapa[i][c] = 5;
                    atualizarTela();
                    droparPowerUp( i , c );
                    break;
                }
                if (armadilhas.containsKey(i + "|" + c)) {
                    detonarArmadilha(i, c);
                    break;
                }
                if ( mapa[i][c] == 1 )
                    break;
                else {
                        mapa[i][c] = 5;
                }
            }

            int baixo = linha + 2;
            for ( int i = l + 1 ; i <= baixo; i++ ){
                if( mapa[i][c] == 2 ){
                    mapa[i][c] = 5;

                    atualizarTela();
                    droparPowerUp( i , c );
                    break;
                }
                if (armadilhas.containsKey(i + "|" + c)) {
                    detonarArmadilha(i, c);
                    break;
                }
                if ( mapa[i][c] == 1 )
                    break;
                else {
                        mapa[i][c] = 5;
                }
            }
        for( int i = inimigosArray.size() - 1; i >= 0; i-- ){
            Inimigo inimigo = inimigosArray.get(i);
                
            if( mapa[inimigo.getY()][inimigo.getX()] == 5){
                Personagem p = (Personagem) inimigo;
                p.setVida( p.getVida() - 1 );
                if( p.getVida() == 0){
                    inimigo.pararMovimento();
                    inimigosArray.remove(i);
                    jogador.somarPontos( 100 );
                    atualizarTela();
                }
            }
                    
        }
            
            
        if (mapa[jogadorLinha][jogadorColuna] == 5 || (jogadorLinha == linha && jogadorColuna == coluna)) {
            tratarDano();
        }
        
        repaint();
        
        Timer fogoTimer = new Timer(1500, f ->{
                for (int i = 0; i < LINHAS; i++){
                    for (int j = 0; j < COLUNAS; j++){
                        if (mapa[i][j] == 5){
                            String s = i + "|" + j;
                            if( PowerUps.containsKey(s) ){
                                mapa[i][j] = switch ( PowerUps.get(s).getPowerUp() ){
                                    case "VIDA" -> 10;
                                    case "RAIO" -> 11;
                                    case "BS" -> 12;
                                    case "SAIDA" -> 100;
                                    default -> 0;
                                };
                            }else{
                                mapa[i][j] = 0;
                            }
                        } 
                    }
                }
                repaint();
            });
            fogoTimer.setRepeats(false);
            fogoTimer.start();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("Tabuleiro Basico");
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            janela.setContentPane(new JanelaJogo());
            janela.pack();
            janela.setResizable(false);
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
        });
    }
}
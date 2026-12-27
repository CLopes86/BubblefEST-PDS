package game;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import javax.imageio.ImageIO;

import bolha.*;
import mundo.*;
import prof.jogos2D.image.ComponenteAnimado;
import prof.jogos2D.image.ComponenteMultiplo;
import prof.jogos2D.image.ComponenteSimples;
import projetil.*;

/**
 * Classe responsável pela criação dos vários elementos do jogo, desde bolhas a
 * projéteis, Também lê as imagens dos elementos.
 */
public class FabricaBolhasProjeteis {
	// as várias imagens para os elementos gráfcos, como são poucos pode ficar
	// assim, se começarem a ser muitos teremos de mudar para um Mapa
	private final BufferedImage acabamento;
	private final BufferedImage escudosImg[];
	private final BufferedImage parafuso;
	private final BufferedImage rocha;
	private final BufferedImage sorte;
	private final BufferedImage bomba;
	private final BufferedImage triplo;
	private final BufferedImage alvo;
	private final BufferedImage missil;
	private final BufferedImage bombaAnim;
	private final BufferedImage eliminador;
	private Mundo mundo;

	/**
	 * Construtor da fábrica
	 * 
	 * @param m o mundo para o qual a fábrica vai criar os elementos, como o mundo
	 *          pode ter dimensões diferentes, as várias imagens têm de ser
	 *          adaptadas ao mundo
	 */
	public FabricaBolhasProjeteis(Mundo m) {
		this.mundo = m;
		acabamento = carregarDimensionar("data/art/acabamento.png");
		parafuso = carregarDimensionar("data/art/aparafusada.png");
		rocha = carregarDimensionar("data/art/rocha.png");
		BufferedImage imgs[] = { carregarDimensionar("data/art/corrente_1.png"),
				carregarDimensionar("data/art/corrente_2.png"), carregarDimensionar("data/art/corrente_3.png") };
		escudosImg = imgs;
		bomba = carregarDimensionar("data/art/bomba.png");
		missil = carregar("data/art/missil.png");
		bombaAnim = carregar("data/art/bomba_anim.png");
		triplo = carregarDimensionar("data/art/triplo.png");
		alvo = carregarDimensionar("data/art/alvo.png");
		sorte = carregarDimensionar("data/art/sorte.png");
		// imagem do eliminador, redimensionada ao tamanho de uma bolha
		eliminador = carregarDimensionar("data/art/eliminador.png");
	}

	/**
	 * Cria uma bolha normal
	 * 
	 * @param cor a cor da bolha
	 * @return a bolha criada
	 */
	public Bolha criarBolhaNormal(Cor cor) {
		ComponenteSimples imagem = preparaImagem(cor);
		return new BolhaNormal(cor, imagem);
	}

	/**
	 * Cria uma bolha aparafusada
	 * 
	 * @return a bolha aparafusada
	 */
	public Bolha criarBolhaAparafusada() {
		return new BolhaAparafusada(new ComponenteSimples(parafuso));
	}

	/**
	 * Cria uma bolha rocha
	 * 
	 * @return a bolha rocha
	 */
	public Bolha criarBolhaRocha() {
		return new BolhaRocha(new ComponenteSimples(rocha));
	}

	/**
	 * Cria uma bolha com duas cores
	 * 
	 * @param c1 primeira cor
	 * @param c2 segunda cor
	 * @return a bolha com duas cores
	 */
	public Bolha criarBolha2Cores(Cor c1, Cor c2) {
		return new Bolha2Cores(c1, c2, preparaImagem(c1, c2));
	}

	/**
	 * Cria uma bolha de sorteio
	 * 
	 * @param c cor inicial
	 * @return a bolha de sorteio
	 */
	public Bolha criarBolhaSorteio(Cor c) {
		ComponenteMultiplo imgs[] = new ComponenteMultiplo[Cor.values().length - 1];
		ComponenteSimples sorteImg = new ComponenteSimples(sorte);
		for (int i = 0; i < imgs.length; i++) {
			imgs[i] = new ComponenteMultiplo();
			imgs[i].addComponente(preparaImagem(Cor.values()[i]));
			imgs[i].addComponente(sorteImg);
		}
		// TODO criar a bolha sorteio
		return new BolhaSorteio(c, imgs);
	}

	/**
	 * Cria uma bolha fechada de um dado nível
	 * 
	 * @param b          a bolha a ter o escudo
	 * @param nivelFecho quantas correntes tem a bola
	 * @return a bola fechada
	 */
	public Bolha criarBolhaFechada(Bolha b, int nivelFecho) {
		// preparar as imagens com as correntes
		ComponenteMultiplo imgs[] = new ComponenteMultiplo[nivelFecho + 1];
		for (int i = 0; i < nivelFecho + 1; i++) {
			imgs[i] = new ComponenteMultiplo();
			imgs[i].addComponente(b.getImagem());
			for (int k = 0; k < i; k++)
				imgs[i].addComponente(new ComponenteSimples(escudosImg[k]));
		}
		// TODO criar a bolha fechada
		return new BolhaFechada(b, nivelFecho, imgs);
	}

	/**
	 * Cria uma bolha bomba
	 * 
	 * @param b a bolha com a bomba
	 * @return a bolha bomba
	 */
	public Bolha criarBolhaBomba(Bolha b) {
		ComponenteSimples img = new ComponenteSimples(bomba);
		ComponenteMultiplo imgC = new ComponenteMultiplo();
		imgC.addComponente(b.getImagem());
		imgC.addComponente(img);
		// TODO criar a bolha bomba
		return new BolhaBomba(b, imgC);
	}

	/**
	 * Cria uma bolha de projétil triplo
	 * 
	 * @param b a bolha o projétil
	 * @return a bolha projétil triplo
	 */
	public Bolha criarBolhaTriploProjetil(Bolha b) {
		ComponenteSimples img = new ComponenteSimples(triplo);
		ComponenteMultiplo imgC = new ComponenteMultiplo();
		imgC.addComponente(b.getImagem());
		imgC.addComponente(img);
		
		BolhaTriplo bt = new BolhaTriplo(b, imgC);
		bt.addObservador(mundo);
		// criar a bolha 3 projéteis
		return bt;
	}

	/**
	 * Marca uma bolha da grelha como tendo um alvo
	 * 
	 * @param linha  a linha onde está colocada a bolha a marcar
	 * @param coluna a coluna onde está colocada a bolha a marcar
	 */
	public void marcarBolhaComoAlvo(int linha, int coluna) {
		// ver qual a bolha nas coordenadas
		Bolha b = mundo.getGrelha().getBolha(new Point(coluna, linha));

		// acrescentar a imagem do alvo
		ComponenteSimples img = new ComponenteSimples(alvo);
		ComponenteMultiplo imgC = new ComponenteMultiplo();
		imgC.addComponente(b.getImagem());
		imgC.addComponente(img);
		b.setImagem(imgC);
	}

	/**
	 * Cria um projétil bolha
	 * 
	 * @param pos a posição onde colocar o projétil
	 * @return o projétil criado
	 */
	public Projetil criaProjetilBolha(Point pos) {
		List<Cor> cores = mundo.getGrelha().coresPresentes();
		int idx = ThreadLocalRandom.current().nextInt(cores.size());
		return new ProjetilBolha(criarBolhaNormal(cores.get(idx)), new Point2D.Float(pos.x, pos.y), 10, mundo);
	}

	/**
	 * Cria um projétil míssil
	 * 
	 * @param pos a posição onde colocar o projétil
	 * @return o projétil criado
	 */
	public Projetil criaProjetilMissil(Point pos) {
		ComponenteAnimado anim = new ComponenteAnimado(missil, 3, 3);
		return new ProjetilMissil(anim, new Point2D.Float(pos.x, pos.y), 15, mundo);
	}

	/**
	 * Cria um projétil bomba
	 * 
	 * @param pos a posição onde colocar o projétil
	 * @return o projétil criado
	 */
	public Projetil criaProjetilBomba(Point pos) {
		ComponenteAnimado anim = new ComponenteAnimado(bombaAnim, 3, 3);
		return new ProjetilBomba(anim, new Point2D.Float(pos.x, pos.y), 15, mundo);
	}
	
	/**
	 * Cria um projétil eliminador de cor (o projétil livre).
	 *
	 * @param pos posição de onde é disparado (o lançador)
	 * @return o projétil eliminador
	 */
	public Projetil criaProjetilEliminador(Point pos) {
		// imagem simples (não animada), a mesma velocidade dos outros projéteis (15)
		ComponenteSimples img = new ComponenteSimples(eliminador);
		return new ProjetilEliminador(img, new Point2D.Float(pos.x, pos.y), 15, mundo);
	}
	
	/**
	 * Cria um projétil especial a partir do seu tipo.
	 * O Mundo só sabe o nome do tipo (ex.: "bombas"); é a fábrica que
	 * decide que objeto criar.
	 * Para um projétil especial novo, basta acrescentar aqui uma linha.
	 *
	 * @param tipo o tipo de projétil (o mesmo nome usado no ficheiro .nvl)
	 * @param pos  a posição do lançador
	 * @return o projétil desse tipo
	 */
	public Projetil criarProjetilEspecial(String tipo, Point pos) {
		return switch (tipo) {
		case "misseis" -> criaProjetilMissil(pos);
		case "bombas" -> criaProjetilBomba(pos);
		case "livres" -> criaProjetilEliminador(pos);  
		default -> throw new IllegalArgumentException("Projétil especial desconhecido: " + tipo);
		};
	}

	/**
	 * Prepara uma imagem com um dada cor. Usado para criar uma bolha de uma
	 * qualquer
	 * cor. Desenha um círculo com a cor e depois acrescenta-se uma decoração para
	 * dar um efeito mais tridimensional.
	 * 
	 * @param cor a cor a usar na bolha
	 * @return a imagem já preparada
	 */
	private ComponenteSimples preparaImagem(Cor cor) {
		Grelha grelha = mundo.getGrelha();
		int diametroBolha = grelha.getDiametro();
		BufferedImage img = new BufferedImage(diametroBolha, diametroBolha, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = (Graphics2D) img.getGraphics();
		g.setColor(cor.getColor());
		g.fillOval(0, 0, diametroBolha - 1, diametroBolha - 1);
		g.drawImage(acabamento, 0, 0, null);
		g.dispose();
		ComponenteSimples imagem = new ComponenteSimples(img);
		return imagem;
	}

	/**
	 * Prepara uma imagem de uma bolha com duas cores
	 * 
	 * @param cor1 a primeira cor
	 * @param cor2 a segunda cor
	 * @return a imagem da bolha com duas cores
	 */
	private ComponenteSimples preparaImagem(Cor cor1, Cor cor2) {
		Grelha grelha = mundo.getGrelha();
		int diametroBola = grelha.getDiametro();
		int raioBola = diametroBola / 2;
		BufferedImage img = new BufferedImage(diametroBola, diametroBola, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = (Graphics2D) img.getGraphics();
		AffineTransform old = g.getTransform();
		g.translate(raioBola, raioBola);
		g.rotate(Math.PI / 2);
		g.translate(-raioBola, -raioBola);
		g.setColor(cor1.getColor());
		g.fillArc(0, 0, diametroBola - 1, diametroBola - 1, 90, 180);
		g.setColor(cor2.getColor());
		g.fillArc(0, 0, diametroBola - 1, diametroBola - 1, 270, 180);
		g.fillOval(diametroBola / 4, 0, diametroBola / 2, diametroBola / 2);
		g.setColor(cor1.getColor());
		g.fillOval(diametroBola / 4, diametroBola / 2, diametroBola / 2, diametroBola / 2);
		g.setTransform(old);

		g.drawImage(acabamento, 0, 0, null);
		g.dispose();
		ComponenteSimples imagem = new ComponenteSimples(img);
		return imagem;
	}

	/**
	 * Prepara uma imagem com uma imagem base e acescentando uma camada
	 * 
	 * @param base   a imagem base
	 * @param camada a camada superior a colocar
	 * @return a imagem composta
	 */
	private ComponenteSimples preparaImagem(BufferedImage base, BufferedImage camada) {
		BufferedImage img = new BufferedImage(base.getWidth(), base.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = (Graphics2D) img.getGraphics();
		g.drawImage(camada, 0, 0, null);
		g.dispose();
		ComponenteSimples imagem = new ComponenteSimples(img);
		return imagem;
	}

	/**
	 * Carrega uma imagem do ficheiro indicado e redimsnsiona-a para se adaptar ao
	 * mundo
	 * 
	 * @param f o ficheiro onde está a imagem
	 * @return a imagem já dimensionada para o mundo correto
	 */
	private BufferedImage carregarDimensionar(String f) {
		Grelha grelha = mundo.getGrelha();
		int diametroBolha = grelha.getDiametro();
		BufferedImage orig;
		try {
			orig = ImageIO.read(new File(f));
		} catch (IOException e) {
			throw new RuntimeException("Não consegui ler " + f, e);
		}
		if (orig == null)
			throw new RuntimeException("Formato não suportado: " + f);

		if (orig.getWidth() == diametroBolha && orig.getHeight() == diametroBolha)
			return orig;

		BufferedImage out = new BufferedImage(diametroBolha, diametroBolha, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = out.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.drawImage(orig, 0, 0, diametroBolha, diametroBolha, null);
		g.dispose();
		return out;
	}

	/**
	 * Carrega uma imagem de um ficheiro
	 * 
	 * @param f o fichero de onde carregar a imagem
	 * @return a imagem armazanada no ficheiro
	 */
	private BufferedImage carregar(String f) {
		try {
			return ImageIO.read(new File(f));
		} catch (IOException e) {
			throw new RuntimeException("Não consegui ler " + f, e);
		}
	}
}

package game;

import java.awt.Point;
import java.io.*;

import bolha.Bolha;
import bolha.Cor;
import mundo.*;
import mundo.fimjogo.*;

/**
 * Classe usada para ler um ficheiro com a informação de um nível
 */
public class NivelReader {

	private FabricaBolhasProjeteis fabrica;

	/**
	 * 
	 * @param raio            raio das bolhas a usar neste nível
	 * @param minLinhas       quantas linhas tem de ter no mínimo toda a grelha
	 * @param minLinhasLivres quantas linhas têm de estar livres entre o lançador e
	 *                        a primeira linha ocupada
	 * @param file            ficheiro a ler
	 * @return o mundo associado ao nível
	 * @throws IOException quando a leitura corre mal
	 */
	public Mundo lerNivel(int raio, int minLinhas, int minLinhasLivres, String file) throws IOException {
		try (BufferedReader in = new BufferedReader(new FileReader(file))) {
			// lê a info sobre a largura (número de colunas) que tem e quantas linhas estão
			// preenchidas
			String dimensoes[] = in.readLine().split(",");
			int numColunas = Integer.parseInt(dimensoes[0]);
			int linhasPreenchidas = Integer.parseInt(dimensoes[1]);
			int numLinhasGrelha = Math.max(minLinhas, linhasPreenchidas);

			// cria o mundo
			Mundo m = new Mundo(raio, numLinhasGrelha, minLinhasLivres, numColunas);
			fabrica = m.getFabrica();

			// ler a informação das bolhas nas linhas e colunas
			for (int linha = 0; linha < linhasPreenchidas; linha++) {
				String[] infoBolas = in.readLine().split(",");
				for (int c = 0; c < numColunas; c++) {
					Bolha b = lerBolha(infoBolas[c]);
					if (b != null)
						m.addBolha(linha, c, b);
				}
			}

			// ler os modos de fim de jogo
			FimJogo fj = lerFimJogo(in);
			m.setFimJogo(fj);
			String msgEntrada = in.readLine();
			m.setMensagemInicio(msgEntrada);

			// ler a informação de misseis e bombas
			String linha = in.readLine();
			while (linha != null) {
				String info[] = linha.split(",");
				int numero = Integer.parseInt(info[1]);
				switch (info[0]) {
					case "misseis":
						m.setNumeroMisseis(numero);
						break;
					case "bombas":
						m.setNumeroBombas(numero);
						break;
				}
				linha = in.readLine();
			}

			return m;
		} catch (Exception e) {
			e.printStackTrace();
			throw new IOException();
		}
	}

	/**
	 * Lê a parte de acabar o jogo
	 * 
	 * @param in ficheiro de onde ler as infos
	 * @return o modo de acabar o jogo
	 * @throws IOException se alguma coisa coore mal na leitura
	 */
	private FimJogo lerFimJogo(BufferedReader in) throws IOException {
		// ler objetivos de vitória
		String objetivos[] = in.readLine().split(";");
		// TODO neste momento apenas se processa o primeiro objetivo de vitória, é
		// preciso processar os restantes
		String info[] = objetivos[0].split(",");
		ObjetivoVitoria vitoria = null;
		Object campoVitoria = null;
		switch (info[0]) {
			case "TODAS":
				vitoria = ObjetivoVitoria.TODAS;
				break;
			case "COR":
				vitoria = ObjetivoVitoria.COR;
				campoVitoria = Cor.values()[Integer.parseInt(info[1]) - 1];
				break;
			case "SOCOR":
				vitoria = ObjetivoVitoria.SOCOR;
				campoVitoria = Cor.values()[Integer.parseInt(info[1]) - 1];
				break;
			case "BOLHA":
				vitoria = ObjetivoVitoria.BOLHA;
				int coluna = Integer.parseInt(info[1]);
				int linha = Integer.parseInt(info[2]);
				fabrica.marcarBolhaComoAlvo(linha, coluna);
				campoVitoria = new Point(coluna, linha);
				break;
		}

		// ler objetivos de derrota
		objetivos = in.readLine().split(";");
		// TODO neste momento apenas se processa o primeiro objetivo de derrota, é
		// preciso processar os restantes
		info = objetivos[0].split(",");
		ObjetivoDerrota derrota = null;
		Object campoDerrota = null;
		switch (info[0]) {
			case "JOGADAS":
				derrota = ObjetivoDerrota.JOGADAS;
				campoDerrota = Integer.parseInt(info[1]);
				break;
			case "TEMPO":
				derrota = ObjetivoDerrota.TEMPO;
				campoDerrota = Integer.parseInt(info[1]) * 1000;
				break;
			case "SOCOR":
				derrota = ObjetivoDerrota.SOCOR;
				campoDerrota = Cor.values()[Integer.parseInt(info[1]) - 1];
				break;
			case "LIVRE":
				derrota = ObjetivoDerrota.LIVRE;
		}

		return new FimJogo(vitoria, campoVitoria, derrota, campoDerrota);
	}

	private Bolha lerBolha(String infoBola) {
		char tipo = infoBola.charAt(0); // só o tipo da bola
		String info = infoBola.substring(1); // resto da informação
		Bolha b = switch (tipo) {
			case 'C' -> lerBolaNormal(info);
			case 'D' -> lerBola2Cores(info);
			case 'F' -> lerFechada(info);
			case 'S' -> lerSorteio(info);
			case 'A' -> lerAparafusada(info);
			case 'R' -> lerRocha(info);
			case 'B' -> lerBomba(info);
			case 'T' -> lerBolhaTriplo(info);
			default -> null;
		};
		return b;
	}

	private Bolha lerBolaNormal(String info) {
		int cor = info.charAt(0) - '1';
		return fabrica.criarBolhaNormal(Cor.values()[cor]);
	}

	private Bolha lerBola2Cores(String info) {
		int cor1 = info.charAt(0) - '1';
		int cor2 = info.charAt(1) - '1';
		return fabrica.criarBolha2Cores(Cor.values()[cor1], Cor.values()[cor2]);
	}

	private Bolha lerSorteio(String info) {
		int cor = info.charAt(0) - '1';
		return fabrica.criarBolhaSorteio(Cor.values()[cor]);
	}

	private Bolha lerFechada(String info) {
		String infoResto = info.substring(1);
		int numEscudos = Integer.parseInt(info.substring(0, 1));
		return fabrica.criarBolhaFechada(lerBolha(infoResto), numEscudos);
	}

	private Bolha lerBomba(String info) {
		return fabrica.criarBolhaBomba(lerBolha(info));
	}

	private Bolha lerAparafusada(String info) {
		return fabrica.criarBolhaAparafusada();
	}

	private Bolha lerRocha(String info) {
		return fabrica.criarBolhaRocha();
	}

	private Bolha lerBolhaTriplo(String info) {
		return fabrica.criarBolhaTriploProjetil(lerBolha(info));
	}
}

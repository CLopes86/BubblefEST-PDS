package mundo.fimjogo;


import java.util.ArrayList;   // a implementação de lista que vamos usar
import java.util.List;        // a interface "lista"

import mundo.Mundo;

/**
 * Grupo de objetivos em que TODOS têm de ser atingidos (lógica E).
 * Usado para os objetivos de VITÓRIA: só se ganha quando
 * todos os objetivos de vitória do nível foram cumpridos.
 *
 * É um COMPOSTO do padrão Composite:
 * - guarda uma lista de Objetivo (folhas ou outros grupos);
 * - e também é um Objetivo, por isso o FimJogo usa-o
 *   da mesma forma que usaria um objetivo sozinho.
 */
public class ObjetivoTodos implements Objetivo {
	
	private List<Objetivo> objetivos = new ArrayList<>();
	
	
	public void add(Objetivo o) {
	objetivos.add(o);
	}

	@Override
	public boolean atingido(Mundo m) {
		for (Objetivo o : objetivos) {
			if (!o.atingido(m));
			return false;
		}
		return false;
	}

}

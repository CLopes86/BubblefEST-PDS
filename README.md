<div align="center">

# 🫧 Bubble fEST

**Um Bubble Shooter em Java, redesenhado com Design Patterns**

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-5382A1?style=for-the-badge)
![Eclipse](https://img.shields.io/badge/IDE-Eclipse-2C2255?style=for-the-badge&logo=eclipseide&logoColor=white)
![Estado](https://img.shields.io/badge/estado-em%20testes-orange?style=for-the-badge)

*Trabalho Prático 2 · Padrões e Desenho de Software · 2026/27*
*Universidade Politécnica de Castelo Branco · Escola Superior de Tecnologia*

<img src="docs/screenshot.png" alt="Captura de ecrã do Bubble fEST, nível 1" width="380">

</div>

---

## 📖 Índice

- [Sobre o projeto](#-sobre-o-projeto)
- [Como jogar](#-como-jogar)
- [Bolhas](#-bolhas)
- [Projéteis](#-projéteis)
- [Objetivos de vitória e derrota](#-objetivos-de-vitória-e-derrota)
- [Design Patterns](#-design-patterns)
- [Estrutura do projeto](#-estrutura-do-projeto)
- [Como executar](#-como-executar)
- [Formato dos níveis (.nvl)](#-formato-dos-níveis-nvl)
- [Roadmap](#-roadmap)
- [Autor](#-autor)

---

## 🎯 Sobre o projeto

O **Bubble fEST** é a versão da produtora fictícia *ESTtrenimento* do clássico **Bubble Shooter**.
O jogador dispara bolhas coloridas contra a grelha no topo do ecrã: quando se juntam **3 ou mais
bolhas da mesma cor**, rebentam. As bolhas que ficam soltas (sem ligação ao teto) caem.

O código base foi fornecido pelo docente, **propositadamente mal desenhado**: funciona, mas usa
`switch` sobre tipos, campos `Object` com *casts* e código duplicado. O objetivo deste trabalho é:

1. 🔧 **Refatorar** o sistema aplicando os *design patterns* estudados na unidade curricular;
2. ✨ **Acrescentar** novas bolhas, um novo projétil e objetivos combinados;
3. ✅ **Provar** que o novo desenho é fácil de estender e manter.

---

## 🎮 Como jogar

| Ação | Rato | Teclado |
|:---|:---:|:---:|
| Apontar o lançador | Mover o rato | `←` `→` |
| Disparar | Botão esquerdo | `Espaço` |
| Trocar de projétil | Botão direito | `C` |
| Usar um míssil | — | `M` |
| Usar uma bomba | — | `B` |
| Usar o projétil livre (Eliminador de cor) | — | `E` |
| Desistir e reiniciar o nível | — | `R` |

> 💡 A cor da bolha a disparar é escolhida ao acaso entre as cores que ainda existem na grelha.
> O jogador tem sempre duas bolhas disponíveis e pode alternar entre elas.

---

## 🫧 Bolhas

| Bolha | Código | Descrição | Estado |
|:---|:---:|:---|:---:|
| Normal | `Cx` | Uma cor. Rebenta em grupos de 3 ou mais. Cai se ficar solta. | ✅ |
| 2 Cores | `Dxy` | Rebenta num grupo de qualquer uma das suas duas cores. | ✅ |
| Rocha | `R` | Não tem cor e não rebenta. Fica presa ao teto, às paredes ou a bolhas presas. | ✅ |
| Aparafusada | `A` | Fica sempre presa. Solta-se quando é atingida. | ✅ |
| Sorteio | `Sx` | Muda de cor, ao acaso, sempre que é atingida. | ✅ |
| Fechada | `Fn` | Presa por uma corrente de nível 1 a 3. Cada impacto tira um nível. Pode envolver **qualquer** bolha. | ✅ |
| Bomba | `B` | Ao rebentar, rebenta tudo num raio de 2 células. Pode envolver **qualquer** bolha. | ✅ |
| 3 Projéteis | `T` | Ao rebentar, o disparo seguinte sai triplo, com 15° entre projéteis. Pode envolver **qualquer** bolha. | ✅ |

---

## 🚀 Projéteis

| Projétil | Comportamento | Estado |
|:---|:---|:---:|
| 🔵 Bolha | Ricocheteia nas paredes e prende-se à grelha. Rebenta grupos da sua cor. | ✅ |
| 💣 Bomba | Ricocheteia nas paredes e explode ao tocar na grelha, num raio de 2 células. | ✅ |
| 🚀 Míssil | Voa em linha reta e rebenta tudo o que toca até chegar a uma parede ou ao teto. | ✅ |
| 🎨 Livre: **Eliminador de cor** | Ricocheteia nas paredes e, ao tocar numa bolha, rebenta **todas** as bolhas dessa cor em toda a grelha, mesmo as que não estão ligadas. | ✅ |

> 💡 As bolhas Fechada, Bomba e 3 Projéteis podem **empilhar-se**: `F2BC5` é uma bolha vermelha com uma bomba, fechada com 2 correntes.
> 💡 Qualquer projétil (bolha, bomba, míssil ou livre) pode sair **triplicado**.

---

## 🏆 Objetivos de vitória e derrota

Cada nível pode **combinar vários objetivos**:
- **Vitória:** é preciso cumprir **todos** os objetivos de vitória.
- **Derrota:** basta cumprir **um** dos objetivos de derrota.

<table>
<tr><th>🏆 Vitória</th><th>💀 Derrota</th></tr>
<tr><td valign="top">

| Objetivo | Estado |
|:---|:---:|
| `TODAS` rebentar todas | ✅ |
| `COR` rebentar uma cor | ✅ |
| `SOCOR` deixar só uma cor | ✅ |
| `BOLHA` rebentar uma bolha específica | ✅ |
| `DEIXABOLHA` rebentar todas menos uma | ✅ |

</td><td valign="top">

| Objetivo | Estado |
|:---|:---:|
| `LIVRE` sem limites | ✅ |
| `JOGADAS` limite de jogadas | ✅ |
| `TEMPO` limite de tempo | ✅ |
| `SOCOR` ficar sem a cor | ✅ |
| `DEIXABOLHA` rebentar a bolha proibida | ✅ |

</td></tr>
</table>

> ✅ **Combinar vários objetivos no mesmo nível:** implementado com o padrão Composite.

---

## 🧩 Design Patterns

| Pattern | Onde | Problema que resolve |
|:---|:---|:---|
| **Composite** | Objetivos de fim de jogo (`ObjetivoTodos`, `ObjetivoAlgum`) | Combinar vários objetivos e tratá-los como um só |
| **Composite** | Disparo triplo (`ProjetilTriplo`) | Três projéteis que o `Mundo` trata como um só, sem mudar o `Mundo` |
| **Template Method** | Projéteis com ricochete (`ProjetilRicochete`) | Eliminar o código duplicado entre a bolha, a bomba e o projétil livre |
| **Decorator** | Bolhas Fechada, Bomba e 3 Projéteis (`BolhaDecorator`) | Acrescentar comportamento a *qualquer* bolha sem criar uma subclasse para cada combinação |
| **Observer** | `BolhaTriplo` → `ObservadorTriplo` ◁ `Mundo` | Avisar que o próximo disparo é triplo, sem a bolha conhecer o lançador |
| **Prototype** | `Projetil.clone()` | Triplicar **qualquer** projétil sem saber a sua classe |

### Outras melhorias
- **Projéteis especiais num `Map`:** o `Mundo` guarda as quantidades num `Map<String, Integer>`. Um projétil especial novo não obriga a mudar o `Mundo`.
- **Exceção específica:** `NivelInvalidoException` (verificada). Um ficheiro de nível mal escrito mostra uma mensagem clara, em vez de o jogo terminar com um erro técnico.

---

## 📁 Estrutura do projeto

```
BubblefEST/
├── data/
│   ├── art/          # imagens das bolhas e projéteis
│   ├── fundos/       # imagens da interface
│   ├── mensagens/    # imagens de vitória/derrota
│   └── niveis/       # ficheiros de nível (.nvl)
├── docs/             # imagens do README
├── relatorio/        # relatório do trabalho
└── src/
    ├── bolha/        # hierarquia de bolhas
    ├── efeito/       # efeitos visuais do jogo
    ├── game/         # janela, ciclo de jogo, fábrica e leitura de níveis
    ├── mundo/        # mundo, grelha e lançador
    │   └── fimjogo/  # objetivos de vitória e derrota
    ├── projetil/     # hierarquia de projéteis
    └── prof/         # biblioteca jogos2D (fornecida pelo docente)
```

---

## ▶️ Como executar

**Requisitos:** Java 21 ou superior.

### No Eclipse
1. `File → Import → General → Existing Projects into Workspace`
2. Selecionar a pasta do projeto e clicar em `Finish`
3. Abrir `src/game/ESTouraBolhas.java` → `Run As → Java Application`

### No terminal
Executar **a partir da raiz do projeto**, porque as imagens e os níveis são lidos da pasta `data/`:

```bash
javac -encoding ISO-8859-1 -d bin $(find src -name "*.java")
java -cp bin game.ESTouraBolhas
```

---

## 📝 Formato dos níveis (.nvl)

Cada nível é um ficheiro de texto na pasta `data/niveis/`. Exemplo (`nivel_3.nvl`, resumido):

```text
12,16                       ← colunas, linhas ocupadas
C4,C4,C4,C3,D24, ,R,...     ← uma linha por cada linha da grelha
...
TODAS                       ← objetivo(s) de vitória
JOGADAS,15;TEMPO,60         ← objetivo(s) de derrota, separados por ;
À terceira é de vez!        ← mensagem de início
bombas,1                    ← projéteis especiais
misseis,0
livres,1                    ← projétil livre (Eliminador de cor)
```

---

## 🗺️ Roadmap

- [x] Configurar o repositório Git
- [x] Fim de jogo com objetivos combinados (**Composite**)
- [x] Objetivo `DEIXABOLHA` (vitória e derrota)
- [x] Refatorar os projéteis (**Template Method**)
- [x] Projétil livre: Eliminador de cor
- [x] Bolha Sorteio
- [x] Bolhas Fechada e Bomba (**Decorator**)
- [x] Bolha 3 Projéteis (**Decorator** + **Observer** + **Prototype** + **Composite**)
- [x] Tecla `R` para desistir e reiniciar
- [x] Nível 11
- [x] Exceções (`NivelInvalidoException`)
- [ ] Testar os 11 níveis
- [ ] Relatório final

---

## 👤 Autor

**Cesaltino Lopes**
Licenciatura em Informática e Multimédia · Universidade Politécnica de Castelo Branco

[![GitHub](https://img.shields.io/badge/GitHub-CLopes86-181717?style=flat&logo=github)](https://github.com/CLopes86)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-cesaltino--lopes-0A66C2?style=flat&logo=linkedin)](https://www.linkedin.com/in/cesaltino-lopes)

---

<div align="center">
<sub>Código base e biblioteca <code>prof.jogos2D</code> fornecidos pelos docentes de Padrões e Desenho de Software, para fins académicos.</sub>
</div>

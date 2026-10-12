
Cel przedmiotu: Projektowanie regulatorów i obserwatorów przy użyciu modeli
Nie przepisywanie PID tylko patrzenie na równanie procesu i analiza

Tylko modele liniowe

Na sam koniec złożenie modeli liniowych (rozmyty)
10 modeli liniowych, składamy rezultat -> nieliniowy

Struktura procesu wielowymiarowego:

## Nie STP
Proces: wiele wejść:

u1, ..., un

Wyjścia:
y1, ...., yn

## STP
Ogólna struktura procesu jednowymiarowego:

Wejście: $u$
Wyjście: $y$
Wektor stanu: $x = [x_1, x_2, ..., x_n]^T$

#### Postać równaniowa:

$x_1^·(t) = a_{11} x_1(t) + ... + a_{1n} x_n(t) + b_1u(t)$
$...$
$x_n^·(t) = a_{n1} x_1(t) + ... + a_{nn} x_n(t) + b_nu(t)$

#### Postać macierzowa:
$x'(t) = A x(t) + Bu(t)$
$y(t) = Cx(t) + Du(t)$

$A_{[n,n]}$
$B_{[n,1]}$
$C_{[1,n]}$
$D_{[1,1]}$


#### Modele
Modele **liniowe** do opisu procesów:
- matematyczne
- dynamiczne
- stacjonarne
Model dynamiczny liniowy w przestrzeni stanów

Znamy wektor stanu - wiemy co się dzieje z procesem


Dyskretne  mają parametry bez interpretacji fizycznej
Dyskretne - duże

# Wykład 1

## Sterowalność układu dynamicznego
- Mamy na układ wpływ
- $\exists_{u(t)} \forall_{x(0)}$ : $x(0)$ -> $x(t_{kon})$

Kryterium: układ sterowalny gdy $r[B\, AB \,A^2B\, A^{n-1}B] = n$

## Obserwowalność

Obserwowalny gdy na podstawie pomiaru $y(t)$ obliczamy $x(t)$
Obliczamy = obserwujemy

Obserwator - mierzy wyjście i odtwarza wektor stanu

### Warunek obserwowalności:
Układ obserwowalny gdy

$r[C\,\, CA\,\, CA^2 \,\, CA^{n-1}]^T = n$

## Podział układów dynamicznych
Z punktu widzenia:

- Sterowalność(**S**)
- Obserwowalność(**O**)


|          | S+O | S+~~NO~~               | ~~NS~~+O | ~~NS+NO~~ |
| -------- | --- | ---------------------- | -------- | --------- |
| Wejście  | u   | u                      |          |           |
| Wyjście  | y   | -                      |          |           |
| Przykład |     | Temperatura<br>W pomie |          |           |
Temperatura 



## Odwrócone Wachadło 
Dwie konfiguracje równania wyjścia

$y(t) = [0\,0\,1\,0]$

#### Stabilność
$\forall \lambda_i :  Re(\lambda) < 0$

Rząd sterowalności: 4
Można stabilizować kijek

Rząd obserwowalności: 3
Nie można na podstawie kątu odtworzyć wszystkie zmienne stanu

Gdy mierzymy kąt i położenie
Rząd: 4, układ obserwowalny

## Model nachylenia samolotu
Boeing 747

$$ \alpha' = a_{11} \alpha(t) + a_{12} q(t) + b_1 \delta(t) $$
$$ q' = a_{21} \alpha(t) + a_{22} q(t) + b_2 \delta(t) $$
$$ \phi' = a_{32}  q(t) $$
Stała wysokość i prędkość

$\alpha$ - kąt natarcia
$q$ - prędkość kątowa
$\phi$ - kąt

## Model **liniowy** w przestrzeni stanu:
$x'(t) = A x(t) + Bu(t)$
$y(t) = Cx(t) + Du(t)$

Można otrzymać transmitancję (też model liniowy)

Trzeba wyprowadzić $$$$

$$ G_1(s) = Y(s) / U(s) = C(sI-A)^{-1} B + D$$
I = macierz jedn. nxn
$det(sI-A) \neq 0$
BRAK $x_0$

Transmitancja opisuje to samo bez warunku początkowego

Dla układu nieliniowego NIE DA SIĘ TRANSMITANCJI

### Zadanko
$$\dot x_1 = -2x_1(t) + 5 x_2(t) + u(t)$$
$$\dot x_2 = x_1(t)$$
$$ y(t) = 2x_1(t) + 3x_2(t)$$

$$ A = \begin{bmatrix}
-2 & -5  \\
1 & 0 
\end{bmatrix} $$
$$B = \begin{bmatrix}
1 \\
0 
\end{bmatrix}
$$
$$$$
$$
C = \begin{bmatrix}
2 & 3 
\end{bmatrix}
$$
$$
D = \begin{bmatrix}
0 
\end{bmatrix}
$$
$$(sI-A)^{-1} =  \begin{bmatrix}
s+2 & 5 \\
-1 & s
\end{bmatrix}^{-1} = \begin{bmatrix}
s & -5 \\
1 & s+2
\end{bmatrix} \frac{1}{s^2 + 2s + 5}
$$
$$G(s) = C (sI-A)^{-1} B + D = \begin{bmatrix} 2 & 3 \end{bmatrix} \frac{1}{s^2 + 2s + 5}  \begin{bmatrix}
s & -5 \\
1 & s+2
\end{bmatrix} \begin{bmatrix} 1 \\ 0 \end{bmatrix} = \begin{bmatrix} 2 & 3 \end{bmatrix} \frac{1}{s^2 + 2s + 5} \begin{bmatrix} s \\ 1 \end{bmatrix} + 0 = \frac{2s+3}{s^2+2s+5}$$




Polecenie matlab $$rank$$

Transmitancja to droga na skróty - nie pokazuje zmiennych stanu
Gubi warunek początkowy
Gubi zmienne stanu

### Przydatne polecenia matlab
ss2tf - podajesz macierze A, B, C, D

model = ss(A,B,C,D)
tf(model)

tf - ładniejszy wynik


### Wyznaczenie modelu w przestrzeni stanu na podstawie transmitancji
$$G(s) = \frac{b_{n-1} S^{n-1} + \dots + b_1 s + b_0}{s^n + a_{n-1}s^{n-1} + \dots + a_1 s + a_0} $$
$$G(s) = \frac{b_{n-1} S^{-1} + \dots + b_1 s^{1-n} + b_0^{-n}}{1 + a_{n-1}s^{-1} + \dots + a_1 s^{1-n} + a_0 s^{-n}} $$

$$E(s) = U(s) - (a_{n-1}s^{-1} + \dots + a_1 s^{1-n} + a_0s^{-n}) E(s)$$

$$Y(s) = ({b_{n-1} S^{-1} + \dots + b_1 s^{1-n} + b_0^{-n}}) E(S)$$

#### Rysunek reprezentacji graficznej $G(s)$
Mamy dwa równania
Założenia;
- Układ rzędu n (l.bloków całkującycch)
- bloki całkujące ułożone szeregowo

### Przykład
$$ G(s) = \frac{2s+3}{s^2+5+6} = \frac{2s^{-1}+3s^{-2}}{1+5s^{-1} + 6s^{-2
}}$$

$$E(s) = U(s) - (5s^{-1} + 6s^{-2} ) E(s)$$
$$Y(s) = (2s^{-1}+3s^{-2}) E(s)$$
Narysować


tf2zp

zp2tf
bode

uważać na wersje

### python
python control system library
Wersje - ponizej jedynki



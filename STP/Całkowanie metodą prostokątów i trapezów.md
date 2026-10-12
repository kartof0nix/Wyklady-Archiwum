### Dla przykładu w skrypcie

W idealnym świecie
$$u(kT) = \int_0^{kT} e(\tau) d\tau $$
Więc przyrost tego sygnału
$$u(kT) - u(kT-T) = \int_{kT-T}^{kT} e(\tau) d\tau$$

#### Całkowanie metodą prostokątów
$$ u(k) - u(k-1) = T(e(k-1)$$
$$ u(k) = \frac{T z^{-1}}{1-z^-1} e(k)$$
Całkowanie metodą trapezów jest fajne bo korzystamy też z sygnału e(k) czyli

$$ u(k) = \frac{T}{2} \frac{ 1 + z^{-1}}{1-z^-1} e(k)$$
Operator $s$ to RÓŻNICZKA czyli odwrotność
$$s = \frac{2}{T} \frac{1 - z^{-1}}{1 + z^{-1}}$$

Emulacja , Dyskretna aproksymacja = Patrzymy z perspektywy Ciągłej,  i chcemy zaimplementować
 regulator który jak spojrzymy to zobaczymy najmniej błędu

Ekstrapolacja - patrzymy z perspektywy DYSKRETNEJ, chcemy wiedzieć jak damy dowolny sygnał to jaka transmitacja opiesze sygnał wyjściowy

Należy rozwiązać równanie
$$\frac{K_o }{{\left(T_1 \,s+1\right)}\,{\left(T_2 \,s+1\right)}} = \frac{A}{T_1 s + 1} + \frac{B}{T_2 s + 1}$$
Czyli

$$\forall s :\, A T_2 s + A + B T_1 s + B = K_o $$
Skąd otrzymujemy układ równań
$$ \left\{ \begin{array}{c}
A T_2 + B T_1 = 0 \\
A + B = K_o
\end{array} \right.$$

Co można przekształcić do 
$$ \left\{ \begin{array}{c}
B (T_1-T_2) = -T_2 K_o \\
\end{array} \right.$$
Co daje rozwiązanie
$$ \left\{ \begin{array}{c}
B = \frac{-T_2 K_o}{T_1 - T_2} \\
A = K_o  \frac{T_2 K_o}{T_1 - T_2} = \frac{T_1 K_o}{T_1 - T_2}
\end{array} \right.$$

Transmitancja $Z(\frac{G(s)}{s})$  przedstawia się jako

$$ z^{-T_o / T_p} * Z(\frac{A}{T_1}\frac{1}{s(s+\frac{1}{T_1})} + \frac{B}{T_2}\frac{1}{s(s+\frac{1}{T_2})}) $$
Czyli
$$ z^{-T_o / T_p} \cdot( A \cdot \frac{1-e^\frac{-T_p}{T_1}}{(z-1) (z - e^\frac{-T_p}{T_1})} + B \cdot \frac{1-e^\frac{-T_p}{T_2}}{(z-1) (z - e^\frac{-T_p}{T_2})} )$$
Stąd
$$ G(z) = K_o 
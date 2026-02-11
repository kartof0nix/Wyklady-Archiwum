## Idealny wzmacniacz operacyjny
$$k = \inf$$
$$R_{we} = \inf$$
$$I_{we} = \inf$$

$$R_{wy} = 0$$

## Pętla sprzężenia zwrotnego

![schem](W5a.png)
$$U_- = U_{wy} * \frac{R_1}{R_1+R_2}$$
$$U_{we} = U_+ - U_- = E_g - U_{wy} \frac{R_1}{R_1 + R_2}$$
$$ U_{we} = \frac{U_{wy}}{k} $$
$$   {E_g} =  U_{wy} * (\frac{1}{k} +  \frac{R_1}{R_1+R_2} ) $$
$$ \frac{U_{wy}}{E_g} = \frac{1}{ \frac{1}{k} + \frac{R_1}{R_1+R_2}} $$
Gdy $k \longrightarrow \inf$, $$ \frac{U_wy}{E_g} = \frac{R_1 + R_2}{R_1} = 1 + \frac{R_2}{R_1}$$
## Ogólnie pętla sprzężenia zwrotnego

$$u_{o} = {k_0 u_e} = {(u_i - u_f) * k_0}= {{(u_i - \beta * u_o) *k_0}} $$
$$u_o (1+ k_0 * \beta) = u_i * k_0 $$
$$ \frac{u_o}{u_i} = \frac{k_0}{ 1 + k_0 \beta} = \frac{1}{\frac{1}{k_0} + \beta}$$




![schem](W5b.png)

$$U_- = E_g  + (u_o - E_g) \frac{R_1}{R_1+R_2} $$
$$u_+ = 0$$
$$U_o = -U_- * k_0 $$
$$ - \frac{U_0}{k_0} = E_g  + (u_o - E_g) \frac{R_1}{R_1+R_2}  $$ $$ - U_0 (\frac{1}{k} - \frac{R_1}{R_1+R_2}) = E_g (1 - \frac{R_1}{R_1+R_2}) $$
$$ \frac{U_0}{E_g} = - \frac{(1 -\frac{R_1}{R_1+R_2})}{\frac{1}{k} - \frac{R_1}{R_1+R_2}}  = \frac{R_1 + R_2 - R_1}{\frac{R_1+R_2}{k_0} - R_1} \longrightarrow -\frac{R_2}{R_1} $$
### Rezystancja wejściowa wzmacniacza odracającego
$$ r_{we} = \frac{dU_{we}}{dI_{we}}$$
$$ i_{we} = \frac{E_g - u_o}{R_1 + R_2} $$
$$ u_o = -E_g \frac{R_2}{R_1} $$
$$ i_{we} = E_g \frac{1 + \frac{R_2}{R_1} }{R_1 + R_2} = E_g\frac{1}{R_1}$$

$$ r_{we} = \frac{dU_{we}}{dI_{we}}= \frac{d R_1 i_{we}}{di_{we}} = R_1$$
Wniosek: **zwarcie pozorne**

## O pętli sprzężenia zwrotnego
$$ U_o  = U_i * K(s) - U_o H(s) K(s) $$
$$ U_i * K(s) = U_o ( 1 + H(s) K(s)) $$ 

$$ G(s) = \frac{U_o}{U_i} = \frac{K(s)}{1 + K(s)H(s)} > 0 $$

## Mój układ w pracy - przerzutnik Schmitta
![moj](W5c.png)
U mnie po prostu jest sprzężenie dodatnie i osiąga ścianę.
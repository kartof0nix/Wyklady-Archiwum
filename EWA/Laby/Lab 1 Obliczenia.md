
## Ćwiczenie 1
Dobrać rezystor RG w obwodzie bazy - pewne ale nie przesadne nasycenie bazy

Dane:
$U_{fd} = 1.75V$ 
$R_c = 1k\Omega$
$\beta \thickapprox  400$
$U_{CC} = 10V$


Założenia:
$𝑈_{𝐵𝐸} = 0,7𝑉$
### Wzory

Wyznaczenie wzory na $R_B$
$I_C^{max} = \beta I_B$
Z miarą niepewności..
$I_C^{max} = \frac{1}{k} \beta I_B$

Zakładając niepewnej jakości sprzęt po studentach na labolatorium ustalam
$k=5$
$I_C^{max} = \frac{1}{k} \beta I_B$
Stąd $I_B = k * \frac{I_C^{max}}{\beta}$

Na układzie bazy:
$U_H = I_B * R_B + U_{BE}$
$R_B = \frac{U_H - U_{BE}} {I_B}$

$R_B = \frac{(U_H - U_{BE}) * \beta} {k * I_C^{max} }$

Wyznaczenie $I_C$
$U_{RC} = U_{CC} - U_{fd}$
$I_C = \frac{U_{RC}}{R_{RC}}$

### Wart. liczbowe

| $U_{RC}$ | $I_{C}$ | $I_B$     | $R_B$         |
| -------- | ------- | --------- | ------------- |
| $8.3V$   | $8.3mA$ | $0.104mA$ | $16.4k\Omega$ |

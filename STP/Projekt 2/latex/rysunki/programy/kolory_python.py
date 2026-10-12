import matplotlib.pyplot as plt
import numpy as np
import math 

x = np.linspace(0,2*math.pi,500)
y1 = np.sin(x)
y2 = -np.sin(x)
y3 = np.cos(x)
y4 = -np.cos(x)
y5 = np.sin(x)+np.cos(x)
y6 = np.sin(x)-np.cos(x)
y7 = np.cos(x)-np.sin(x)

plt.rcParams['text.usetex'] = True
plt.rcParams['lines.linewidth'] = 1

plt.plot(x, y1)
plt.plot(x, y2)
plt.plot(x, y3)
plt.plot(x, y4)
plt.plot(x, y5)
plt.plot(x, y6)
plt.plot(x, y7)
plt.xlabel(r'$x$')
plt.ylabel(r'$y$')

% \begin{equation}
%	^0_1T = \left(\begin{array}{cccc} \cos\left(\theta_1\right) & -\sin\left(\theta_1\right) & 0 & 0\\ \sin\left(\theta_1\right) & \cos\left(\theta_1\right) & 0 & 0\\ 0 & 0 & 1 & 0\\ 0 & 0 & 0 & 1 \end{array}\right)
%	\label{T1}
%\end{equation}	

funcion eq = generate_eq(l, h, latex)
    eq = "\\begin{equation}\n"
    eq *= "    ^" + l + "_" + h + "T =" + latex + "\n"
    eq *= "    \\label{T" + l + h + "}\n"
    eq *= "\\end{equation}"
    

end
function G_tf = sym2tf(G_sym, T_p)
    % sym2tf - Konwertuje dyskretne wyrażenie symboliczne na obiekt tf.

    [num_sym, den_sym] = numden(G_sym);
    num_coeff_sym = sym2poly(num_sym);
    den_coeff_sym = sym2poly(den_sym);
    num_coeff = real(double(num_coeff_sym));
    den_coeff = real(double(den_coeff_sym));
    num_coeff = num_coeff(find(num_coeff, 1, 'first'):end);
    den_coeff = den_coeff(find(den_coeff, 1, 'first'):end);
    
    G_tf = tf(num_coeff, den_coeff, T_p);
end
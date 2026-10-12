syms q_1 q_2 q_3  q_5
syms l_1 l_2 l_3 l_4
syms P_dx P_dy P_dz



T1 = Ti(0, 0, l_1, q_1);
T2 = Ti(0, -pi/2, 0, -pi/2 + q_2);
T3 = Ti(l_2, 0, 0, q_3);
T4 = Ti(l_3, 0, 0, pi/2-q_3-q_2);
T5 = Ti(l_4, -pi/2, 0, -q_5);

T01 = T1
T12 = T2
T23 = T3
T34 = T4
T45 = T5

T05 = simplify(T01 * T12 * T23 * T34 * T45)

R0 = subs(T05, q_1, pi/4);
R0 = subs(R0, q_2, 0);
R0 = subs(R0, q_3, 0);
R0 = subs(R0, q_5, -pi/4)


Td = [1 0 0 P_dx; 0 -1 0 P_dy; 0 0 -1 P_dz; 0 0 0 1]

% q1
q1_a = simplify(T12 * T23 * T34 * T45)
q1_b = simplify(T01^-1 * Td)

% q5
q5_a = simplify(T2 * T3 * T4)
q5_b = simplify(T1^-1 * Td * T5^-1);
q5_b = subs(q5_b, q_5, -q_1)

% q2
q3_a = simplify(T3 * T4)
q3_b = simplify( T2^-1  * T1^-1 * Td * T5^-1 );
q3_b = simplify(subs(q3_b, q_5, -q_1))


% q2
q2_a = simplify(T2)
q2_b = simplify( T1^-1 * Td * T5^-1 * T4^-1 * T3^-1 );
q2_b = simplify(subs(q2_b, q_5, -q_1))


% q3
q3_a = simplify(T3)
q3_b = simplify( T2^-1 * T1^-1 * Td * T5^-1 * T4^-1 );
q3_b = simplify(subs(q3_b, q_5, -q_1))



% q4
q4_a = simplify(T4)
q4_b = simplify(T3^-1 * T2^-1 * T1^-1 * Td * T5^-1 );
q4_b = simplify(subs(q4_b, q_5, -q_1))


eq1_a = str2sym('l_1*sin(q_2) - l_4*cos(q_2) - P_dz*sin(q_2) - l_3*sin(q_3) + P_dx*cos(q_1)*cos(q_2) + P_dy*cos(q_2)*sin(q_1)')

generate_eq(0, 1, T1);
generate_eq(1, 2, T2);
generate_eq(2, 3, T3);
generate_eq(3, 4, T4);
generate_eq(4, 5, T5);

generate_eq(0, 5, T05);
generate_eq(1, 5, T1*T2*T3*T4*T5);
generate_eq(1, 4, T1*T2*T3*T4);


function T = Ti(a, alpha, d, theta)
    % Convert inputs to symbolic to ensure exact computations
    a = sym(a);
    alpha = sym(alpha);
    d = sym(d);
    theta = sym(theta);
    
    ct = cos(theta);
    st = sin(theta);
    ca = cos(alpha);
    sa = sin(alpha);
    
    T = [
        ct,     -st,    0, a;
        st*ca, ct*ca, -sa, -d*sa;
        st*sa, ct*sa, ca, d*ca;
        0,     0,     0, 1
    ];
    
    % Simplify to eliminate numerical artifacts in symbolic computations
    T = simplify(T);
end


function Rx = Rot_x(a)
    Rx = [1 0 0; 0 cos(a) -sin(a); 0 sin(a) cos(a)];
end

function Rz = Rot_z(a)
    Rz = [cos(a) -sin(a) 0; sin(a) cos(a) 0; 0 0 1];
end


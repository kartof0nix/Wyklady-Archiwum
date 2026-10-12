syms q_1 q_2 q_3  q_5
syms l_1 l_2 l_3 l_4
syms P_dx P_dy P_dz


R1 = Rot_z(q_1);
T1 = [R1 zeros(3, 1); zeros(1, 3) 1];

T1i = [R1.' zeros(3, 1); zeros(1, 3) 1];

R2 = Rot_y(q_2);
T2 = [R2 zeros(3, 1); zeros(1, 3) 1];
T2(3, 4) = l_1;

R3 = Rot_y(q_3);
T3 = [R3 zeros(3, 1); zeros(1, 3) 1];
T3(3, 4) = l_2;
T3i = simplify(T3^-1)

R4 = Rot_y(pi/2 - q_3 - q_2 );
T4 = [R4 zeros(3, 1); zeros(1, 3) 1];
T4(3, 4) = l_3;

T4i = simplify(T4^-1)

R5 = Rot_x(q_5);
T5 = [R5 zeros(3, 1); zeros(1, 3) 1];
T5(3, 4) = l_4;

T5i = simplify(T5^-1)


T1
T2
T3
T4
T5
T1 * T2 * T3 * T4 * T5

Td = [0 1 0 P_dx; 0 0 1 P_dy; -1 0 0 P_dz; 0 0 0 1]

function Ry = Rot_y(a)
    Ry = [cos(a) 0 sin(a); 0 1 0;  -sin(a) 0 cos(a)];
end


function Rx = Rot_x(a)
    Rx = [1 0 0; 0 cos(a) -sin(a); 0 sin(a) cos(a)];
end

function Rz = Rot_z(a)
    Rz = [cos(a) -sin(a) 0; sin(a) cos(a) 0; 0 0 1];
end
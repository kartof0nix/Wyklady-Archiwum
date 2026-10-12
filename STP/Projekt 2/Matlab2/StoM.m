function M = StoM(s,N, Nu)
%UNTITLED6 Summary of this function goes here
%   Detailed explanation goes here
arguments (Input)
    s (1, :) double
    N int32
    Nu int32
end

arguments (Output)
    M(:,:) double
end
D = length(s);
assert(Nu <= D);

M = zeros(N, Nu);
s = [s, ones(1, N) * s(end)];
for i = 1:Nu
    M(i:N,i)=   (s(1:N+1-i))';
end


end
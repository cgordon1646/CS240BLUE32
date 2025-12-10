ADDI    $t0, $zero, 14
ADDI    $t1, $zero, 6
ADDI    $t2, $zero, 0

SNAP    $t0, $t0 allowed

PASS    $t2, $t0, $t1      # WR = QB + RB = 14 + 6 = 20
WHISTLE

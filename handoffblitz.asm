ADDI    $t0, $zero, 12 
ADDI    $t1, $zero, 0

HANDOFF $t1, $t0
ADDI    $t2, $zero, 3

BLITZ   $t1, $t1, $t2
WHISTLE

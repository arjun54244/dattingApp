<?php
function counter() { static $count = 0; $count++; echo $count; }
 counter();
  // Outputs: 1
   counter();
    // Outputs: 2
    counter();
     // Outputs: 3
?>
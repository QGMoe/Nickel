infixr:55 "丨" => OrOp.or
notation "<" X:51 ">" => X

/-- 兜底定义 -/
def CatchAll {Neume : Type} [OrOp Neume] (X : Neume) : Prop := ∀ Y : Neume , X 丨 Y = X

public class Neumatic (Neume : Type) extends Mul Neume, OrOp Neume where
  /-- 忽略算子 -/
  skip : Neume
  /-- 屏蔽算子 -/
  mask : Neume
  /-- 收尾节点 -/
  closing : Neume
  /-- 截止节点 -/
  cutoff : Neume

  -- 连接操作
  /-- 连接结合律 -/
  concatenation_associativity: ∀ X Y Z : Neume, <X * Y> * Z = X * <Y * Z>
  /-- 忽略律 -/
  skip_law: ∀ X : Neume, X * skip = X
  /-- 收尾律 -/
  closing_law: ∀ X : Neume, closing * X = closing
  /-- 截止律 -/
  cutoff_law: ∀ X : Neume, cutoff * X = cutoff
  -- 或操作
  /-- 或结合律 -/
  or_associativity: ∀ X Y Z : Neume, <X 丨 Y> 丨 Z = X 丨 <Y 丨 Z>
  /-- 略过律 -/
  bypass_law: ∀ X : Neume, mask 丨 X = X
  /-- 兜底律 -/
  catch_all_law: ∀ X : Neume, closing 丨 X = closing
  -- todo


notation "<>" => Neumatic.skip
notation "#" => Neumatic.mask
notation "$" => Neumatic.closing
notation "!" => Neumatic.cutoff

